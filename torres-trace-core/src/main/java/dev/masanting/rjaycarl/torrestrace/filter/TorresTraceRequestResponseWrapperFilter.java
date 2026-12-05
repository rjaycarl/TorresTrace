package dev.masanting.rjaycarl.torrestrace.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jetbrains.annotations.NotNull;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;

/**
 * Servlet filter that wraps HTTP requests and responses to enable
 * TorresTrace request/response caching.
 * <p>
 * This filter ensures that both {@link HttpServletRequest} and
 * {@link HttpServletResponse} are wrapped with Spring's
 * {@link ContentCachingRequestWrapper} and
 * {@link ContentCachingResponseWrapper}, allowing request and response
 * bodies to be read multiple times for tracing, logging, or replay purposes.
 * </p>
 *
 * <p>
 * Responsibilities:
 * <ul>
 *     <li>Remove any previous trace start time or internal authorization attributes from the request</li>
 *     <li>Wrap the request and response if they are not already wrapped</li>
 *     <li>Delegate the request to the filter chain</li>
 *     <li>Ensure the response body is copied back to the original response after processing</li>
 * </ul>
 * </p>
 *
 * <p>
 * The filter is ordered with {@link Ordered#HIGHEST_PRECEDENCE} to run
 * early in the filter chain.
 * </p>
 * <p>
 * Example usage:
 * <pre>{@code
 * // Registered through FilterConfig
 * // Automatically wraps incoming requests and outgoing responses for tracing
 * }</pre>
 * </p>
 *
 * @author r-jay.carl.torres
 * @since v1.0.0
 */
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TorresTraceRequestResponseWrapperFilter extends OncePerRequestFilter {

    private final int requestContentCacheLimit;

    public TorresTraceRequestResponseWrapperFilter(int requestContentCacheLimit) {
        this.requestContentCacheLimit = requestContentCacheLimit;
    }

    /**
     * Wraps the request and response for caching, removes old trace attributes,
     * and ensures the response body is copied back after filter chain execution.
     *
     * @param request     the incoming {@link HttpServletRequest}
     * @param response    the outgoing {@link HttpServletResponse}
     * @param filterChain the {@link FilterChain} to delegate the request/response to
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException      if an I/O error occurs during processing
     */
    @Override
    protected void doFilterInternal(@NotNull HttpServletRequest request,
                                    @NotNull HttpServletResponse response,
                                    @NotNull FilterChain filterChain) throws ServletException, IOException {
        request.removeAttribute("X-TorresTraceStartTime");
        request.removeAttribute("dev.masanting.torrestrace.INTERNAL_AUTHORIZED");

        var wrappedRequest = (request instanceof ContentCachingRequestWrapper req) ? req : new ContentCachingRequestWrapper(request, Math.max(1, requestContentCacheLimit));
        var wrappedResponse = (response instanceof ContentCachingResponseWrapper res) ? res : new ContentCachingResponseWrapper(response);

        try {
            filterChain.doFilter(wrappedRequest, wrappedResponse);
        } finally {
            wrappedResponse.copyBodyToResponse();
        }
    }
}
