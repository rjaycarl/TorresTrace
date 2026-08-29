package dev.masanting.rjaycarl.torrestrace.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.masanting.rjaycarl.torrestrace.domain.TraceEntity;
import dev.masanting.rjaycarl.torrestrace.config.TorresTraceProperties;
import dev.masanting.rjaycarl.torrestrace.dto.HttpRequestData;
import dev.masanting.rjaycarl.torrestrace.exception.ReplayFailedException;
import dev.masanting.rjaycarl.torrestrace.util.SensitiveDataRedactor;
import dev.masanting.rjaycarl.torrestrace.util.TraceHeaders;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.util.Locale;
import java.util.Map;

/**
 * Service responsible for replaying stored HTTP traces.
 * <p>
 * This service reconstructs the original HTTP request from a {@link TraceEntity}
 * and re-executes it using {@link RestTemplate}. Useful for debugging, QA, or
 * auditing purposes.
 * </p>
 *
 * <p>
 * Example usage:
 * <pre>{@code
 * TraceEntity trace = storageService.findById(1L);
 * ResponseEntity<String> response = replayService.replay(trace);
 * }</pre>
 * </p>
 *
 * <p>
 * Throws {@link ReplayFailedException} if the replay attempt fails for any reason.
 * </p>
 *
 * @author r-jay.carl.torres
 * @see TraceEntity
 * @see HttpRequestData
 * @see RestTemplate
 * @see ReplayFailedException
 * @since v1.0.0
 */
@Service
@RequiredArgsConstructor
public class ReplayService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final TorresTraceProperties properties;

    /**
     * Replays a captured {@link TraceEntity} exactly as it was recorded.
     * <p>
     * The method reconstructs the HTTP method, headers, URL, and body from the
     * trace and executes it using {@link RestTemplate}.
     * </p>
     *
     * @param traceEntity the trace to replay
     * @return the {@link ResponseEntity} returned by the replayed request
     * @throws ReplayFailedException if the replay fails (e.g., JSON parsing errors, HTTP errors)
     */
    public ResponseEntity<String> replay(TraceEntity traceEntity) {
        try {
            HttpRequestData requestData = objectMapper.readValue(
                    traceEntity.getRequestDataJson(),
                    HttpRequestData.class
            );

            HttpHeaders headers = new HttpHeaders();
            if (requestData.headers() != null) {
                requestData.headers().forEach((name, value) -> {
                    if (!SensitiveDataRedactor.isSensitiveHeader(name) && !SensitiveDataRedactor.isRedactedValue(value)) {
                        headers.add(name, value);
                    }
                });
            }
            headers.set(TraceHeaders.REPLAY_REQUEST, "true");

            HttpEntity<String> entity = new HttpEntity<>(requestData.body(), headers);
            HttpMethod method = HttpMethod.valueOf(requestData.method());

            String targetUrl = replayUrl(requestData);
            assertAllowedReplayTarget(targetUrl);
            return restTemplate.exchange(targetUrl, method, entity, String.class);

        } catch (Exception e) {
            throw new ReplayFailedException(traceEntity.getId(), "Failed to replay trace", e);
        }
    }

    private String replayUrl(HttpRequestData requestData) {
        URI uri = URI.create(requestData.url());
        if (uri.isAbsolute()) {
            return uri.toString();
        }

        String host = headerValue(requestData.headers(), HttpHeaders.HOST);
        if (host == null || host.isBlank()) {
            throw new IllegalArgumentException("Cannot replay a relative URL without a Host header");
        }

        String scheme = headerValue(requestData.headers(), "X-Forwarded-Proto");
        if (scheme == null || scheme.isBlank()) {
            scheme = "http";
        }

        String path = requestData.url().startsWith("/") ? requestData.url() : "/" + requestData.url();
        return scheme + "://" + host + path;
    }

    private String headerValue(Map<String, String> headers, String name) {
        if (headers == null) {
            return null;
        }

        return headers.entrySet().stream()
                .filter(entry -> entry.getKey().equalsIgnoreCase(name))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(null);
    }

    private void assertAllowedReplayTarget(String targetUrl) {
        String host = URI.create(targetUrl).getHost();
        if (host == null || properties.getReplayAllowedHosts() == null
                || properties.getReplayAllowedHosts().stream()
                .noneMatch(host::equalsIgnoreCase)) {
            throw new IllegalArgumentException("Replay target host is not allowed: " + host);
        }
    }
}
