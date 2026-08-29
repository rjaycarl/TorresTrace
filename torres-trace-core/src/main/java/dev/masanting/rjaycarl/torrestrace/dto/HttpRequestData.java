package dev.masanting.rjaycarl.torrestrace.dto;

import java.util.Map;

/**
 * Data Transfer Object representing an HTTP request captured by TorresTrace.
 * <p>
 * This record is used to store essential details of an HTTP request for
 * tracing and auditing purposes, including method, URL, headers, body, and correlation ID.
 * </p>
 *
 * <p>
 * Fields:
 * <ul>
 *     <li>{@code method} – HTTP method (e.g., GET, POST, PUT)</li>
 *     <li>{@code url} – full request URL</li>
 *     <li>{@code headers} – map of HTTP headers</li>
 *     <li>{@code body} – request payload</li>
 *     <li>{@code correlationId} – unique identifier for tracing requests across services</li>
 * </ul>
 * </p>
 *
 * <p>
 * <p>
 * Example usage:
 * <pre>{@code
 * Map<String, String> headers = Map.of("Content-Type", "application/json");
 * HttpRequestData requestData = new HttpRequestData(
 *     "POST",
 *     "https://api.example.com/resource",
 *     headers,
 *     "{\"name\":\"TorresTrace\"}",
 *     "abc123-correlation-id"
 * );
 * }</pre>
 *
 * <p>
 * Typically used alongside {@link HttpResponseData} to form a complete trace.
 * </p>
 *
 * @author r-jay.carl.torres
 * @since v1.0.0
 */
public record HttpRequestData(
        String method,
        String url,
        Map<String, String> headers,
        String body,
        String correlationId
) {
}
