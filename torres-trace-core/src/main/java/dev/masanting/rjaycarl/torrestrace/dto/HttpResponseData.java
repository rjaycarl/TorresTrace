package dev.masanting.rjaycarl.torrestrace.dto;

import java.util.Map;

/**
 * Data Transfer Object representing an HTTP response captured by TorresTrace.
 * <p>
 * This record is used to store the essential details of an HTTP response for
 * tracing and auditing purposes, including status code, headers, body, and any error message.
 * </p>
 *
 * <p>
 * Fields:
 * <ul>
 *     <li>{@code responseStatus} – HTTP response status code (e.g., 200, 404, 500)</li>
 *     <li>{@code headers} – map of HTTP response headers</li>
 *     <li>{@code body} – response payload; may be truncated in practice to prevent excessive memory usage</li>
 *     <li>{@code errorMessage} – optional error message if the request resulted in an exception or failure</li>
 * </ul>
 * </p>
 *
 * <p>
 * Typically used together with {@link HttpRequestData} to form a complete trace
 * of an HTTP interaction for logging, analysis, or replay.
 * </p>
 * <p>
 * Example usage:
 * <pre>{@code
 * Map<String, String> headers = Map.of("Content-Type", "application/json");
 * HttpResponseData responseData = new HttpResponseData(
 *     200,
 *     headers,
 *     "{\"status\":\"ok\"}",
 *     null
 * );
 * }</pre>
 *
 * @author r-jay.carl.torres
 * @since v1.0.0
 */
public record HttpResponseData(
        int responseStatus,
        Map<String, String> headers,
        String body,
        String errorMessage
) {
}
