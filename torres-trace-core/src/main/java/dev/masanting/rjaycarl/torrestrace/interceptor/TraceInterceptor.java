package dev.masanting.rjaycarl.torrestrace.interceptor;

import dev.masanting.rjaycarl.torrestrace.advice.TraceAspect;
import dev.masanting.rjaycarl.torrestrace.annotation.EnableTorresTrace;
import dev.masanting.rjaycarl.torrestrace.config.TorresTraceProperties;
import dev.masanting.rjaycarl.torrestrace.domain.TraceEntity;
import dev.masanting.rjaycarl.torrestrace.dto.HttpRequestData;
import dev.masanting.rjaycarl.torrestrace.dto.HttpResponseData;
import dev.masanting.rjaycarl.torrestrace.filter.TorresTraceRequestResponseWrapperFilter;
import dev.masanting.rjaycarl.torrestrace.service.StorageService;
import dev.masanting.rjaycarl.torrestrace.util.HttpUtil;
import dev.masanting.rjaycarl.torrestrace.util.LoggerUtil;
import dev.masanting.rjaycarl.torrestrace.util.SensitiveDataRedactor;
import dev.masanting.rjaycarl.torrestrace.util.TraceHeaders;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.UnsupportedEncodingException;
import java.time.Instant;
import java.util.AbstractMap;
import java.util.List;
import java.util.Optional;

/**
 * Spring MVC interceptor for capturing and persisting HTTP request and response traces.
 * <p>
 * This {@link HandlerInterceptor} works together with {@link TorresTraceRequestResponseWrapperFilter}
 * to record requests and responses for monitoring, replay, and analysis.
 * </p>
 *
 * <p>
 * Responsibilities:
 * <ul>
 *     <li>Marks requests with a start timestamp in {@link #preHandle}</li>
 *     <li>Determines whether a request should be traced based on properties, annotations, and exclusions</li>
 *     <li>Extracts HTTP request and response data from {@link ContentCachingRequestWrapper} and {@link ContentCachingResponseWrapper}</li>
 *     <li>Calculates request duration</li>
 *     <li>Saves a {@link TraceEntity} using {@link StorageService}</li>
 *     <li>Logs trace data and errors using {@link LoggerUtil}</li>
 * </ul>
 * </p>
 *
 * <p>
 * Tracing can be enabled/disabled globally via {@link TorresTraceProperties#enabled} and can
 * be selectively applied to controllers annotated with {@link EnableTorresTrace}.
 * Requests matching excluded paths are ignored.
 * </p>
 *
 * <p>
 * Example usage:
 * <pre>{@code
 * @Bean
 * public TraceInterceptor traceInterceptor(StorageService storageService, TorresTraceProperties properties) {
 *     return new TraceInterceptor(storageService, properties);
 * }
 * }</pre>
 * </p>
 *
 * <p>
 * The interceptor works with optional correlation IDs provided in request headers
 * to link traces across services.
 * </p>
 *
 * @author r-jay.carl.torres
 * @see TorresTraceProperties
 * @see TraceEntity
 * @see HttpRequestData
 * @see HttpResponseData
 * @see LoggerUtil
 * @since v1.0.0
 */
@Slf4j
@RequiredArgsConstructor
public class TraceInterceptor implements HandlerInterceptor {

    private static final String TRACE_START_TIME_ATTR = "X-TorresTraceStartTime";

    private final StorageService storageService;
    private final TorresTraceProperties properties;

    /**
     * Adds a trace start time attribute to the request if tracing is enabled.
     *
     * @param request  the HTTP servlet request
     * @param response the HTTP servlet response
     * @param handler  the chosen handler to execute
     * @return always {@code true} to continue request processing
     */
    @Override
    public boolean preHandle(@NotNull HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull Object handler) {
        if (properties.isEnabled()) {
            request.setAttribute(TRACE_START_TIME_ATTR, System.currentTimeMillis());
        }

        return true;
    }

    /**
     * Determines whether the controller or method has tracing enabled via {@link EnableTorresTrace}.
     *
     * @param hm the handler method
     * @return {@code true} if tracing is enabled on the handler
     */
    private boolean isTraceEnabled(@NotNull HandlerMethod hm) {
        return hm.getBeanType().isAnnotationPresent(EnableTorresTrace.class)
                || hm.getMethod().isAnnotationPresent(EnableTorresTrace.class);
    }

    /**
     * Captures and persists trace data after request completion, including request/response bodies,
     * duration, and exceptions.
     *
     * @param request  the HTTP servlet request
     * @param response the HTTP servlet response
     * @param handler  the chosen handler to execute
     * @param ex       any exception thrown during handler execution, or {@code null}
     */
    @Override
    public void afterCompletion(@NotNull HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull Object handler, Exception ex) {
        if (!shouldTrace(request, handler)) {
            return;
        }

        request.setAttribute("X-TorresTraceRECORDED", true);

        Optional.of(request)
                .map(this::asRequestWrapper)
                .flatMap(reqWrapper -> Optional.of(response)
                        .map(this::asResponseWrapper)
                        .map(respWrapper -> new AbstractMap.SimpleEntry<>(reqWrapper, respWrapper))
                )
                .ifPresent(entry -> {
                    var reqWrapper = entry.getKey();
                    var respWrapper = entry.getValue();
                    var duration = calculateDuration(request);
                    var correlationId = correlationId(reqWrapper);

                    try {
                        var requestData = SensitiveDataRedactor.redact(
                                extractRequestData(reqWrapper),
                                properties.getRedactedHeaders(),
                                properties.getRedactedJsonFields()
                        );
                        var responseData = SensitiveDataRedactor.redact(
                                extractResponseData(respWrapper, ex),
                                properties.getRedactedHeaders(),
                                properties.getRedactedJsonFields()
                        );
                        var entity = new TraceEntity(requestData, responseData, duration, Instant.now());

                        storageService.saveTrace(entity);

                        LoggerUtil.logTrace(correlationId, request.getMethod(), request.getRequestURI(), response.getStatus(), duration);

                    } catch (Exception e) {
                        LoggerUtil.logTraceError(correlationId, request.getMethod(), request.getRequestURI(), e);
                    }
                });
    }

    private boolean shouldTrace(HttpServletRequest request, Object handler) {
        if (!properties.isEnabled()) return false;
        if (Boolean.parseBoolean(request.getHeader(TraceHeaders.REPLAY_REQUEST))) return false;
        if (!(handler instanceof HandlerMethod hm)) return false;
        if (properties.isAnnotationRequired() && !isTraceEnabled(hm)) return false;

        if (!isTraceEnabled(hm) && request.getAttribute("X-TorresTraceRECORDED") != null) {
            return false;
        }

        if (isExcluded(request.getRequestURI())) return false;

        return !(request.getAttribute(TraceAspect.TRACE_ENABLED_ATTR) instanceof Boolean b && !b);
    }

    private ContentCachingRequestWrapper asRequestWrapper(HttpServletRequest request) {
        return request instanceof ContentCachingRequestWrapper w ? w : null;
    }

    private ContentCachingResponseWrapper asResponseWrapper(HttpServletResponse response) {
        return response instanceof ContentCachingResponseWrapper w ? w : null;
    }

    private long calculateDuration(@NotNull HttpServletRequest request) {
        return Optional.ofNullable(request.getAttribute(TRACE_START_TIME_ATTR))
                .filter(Long.class::isInstance)
                .map(Long.class::cast)
                .map(start -> System.currentTimeMillis() - start)
                .orElse(0L);
    }

    private String correlationId(ContentCachingRequestWrapper reqWrapper) {
        return Optional.ofNullable(reqWrapper)
                .map(w -> w.getHeader("X-Correlation-ID"))
                .orElse("-");
    }

    private HttpRequestData extractRequestData(ContentCachingRequestWrapper wrapper) {
        return Optional.ofNullable(wrapper)
                .map(w -> {
                    try {
                        var body = readCapturedBody(w.getContentAsByteArray(), w.getCharacterEncoding());
                        return HttpUtil.extractRequest(w, body);
                    } catch (UnsupportedEncodingException e) {
                        throw new RuntimeException(e);
                    }
                })
                .orElse(null);
    }

    private HttpResponseData extractResponseData(ContentCachingResponseWrapper wrapper, Exception ex) {
        return Optional.ofNullable(wrapper)
                .map(w -> {
                    try {
                        var body = readCapturedBody(w.getContentAsByteArray(), w.getCharacterEncoding());
                        return HttpUtil.extractResponse(w, body, ex);
                    } catch (UnsupportedEncodingException e) {
                        throw new RuntimeException(e);
                    }
                })
                .orElse(null);
    }

    private String readCapturedBody(byte[] content, String encoding) throws UnsupportedEncodingException {
        int length = Math.min(content.length, properties.getMaxPayloadSize());
        return new String(content, 0, length, encoding);
    }

    private boolean isExcluded(@NotNull String uri) {
        var defaultExcludes = List.of("/swagger-", "/v3/api-docs/", "/webjars/", "/favicon.ico", "/error", "/actuator/", "torres-trace");

        boolean isDefaultExcluded = defaultExcludes.stream().anyMatch(uri::contains);
        boolean isUserExcluded = properties.getExcludePaths() != null && properties.getExcludePaths().stream().anyMatch(uri::contains);

        return isDefaultExcluded || isUserExcluded;
    }

}