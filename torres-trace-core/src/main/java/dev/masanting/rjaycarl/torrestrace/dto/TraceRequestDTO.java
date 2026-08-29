package dev.masanting.rjaycarl.torrestrace.dto;

/**
 * Data Transfer Object representing a traced HTTP request.
 * <p>
 * Implements {@link TraceDTO} as part of the sealed trace DTO hierarchy.
 * This record stores essential information about the HTTP request
 * captured by TorresTrace.
 * </p>
 *
 * <p>
 * Fields:
 * <ul>
 *     <li>{@code method} – HTTP method (e.g., GET, POST, PUT)</li>
 *     <li>{@code url} – full request URL</li>
 *     <li>{@code requestHeaders} – serialized HTTP headers as a String</li>
 *     <li>{@code requestBody} – request payload as a String</li>
 *     <li>{@code correlationId} – unique identifier for tracing the request across services</li>
 * </ul>
 * </p>
 * <p>
 * Example usage:
 * <pre>{@code
 * TraceRequestDTO requestDto = new TraceRequestDTO(
 *     "POST",
 *     "https://api.example.com/resource",
 *     "{\"Content-Type\":\"application/json\"}",
 *     "{\"name\":\"TorresTrace\"}",
 *     "abc123-correlation-id"
 * );
 * }</pre>
 * </p>
 *
 * @author r-jay.carl.torres
 * @since v1.0.0
 */
public record TraceRequestDTO(
        String method,
        String url,
        String requestHeaders,
        String requestBody,
        String correlationId
) implements TraceDTO {
}
