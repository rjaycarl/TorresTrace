package dev.masanting.rjaycarl.torrestrace.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.Instant;

/**
 * Data Transfer Object representing a traced HTTP response.
 * <p>
 * Implements {@link TraceDTO} as part of the sealed trace DTO hierarchy.
 * This record stores information about an HTTP request/response interaction,
 * including the request, response, execution duration, and creation timestamp.
 * </p>
 *
 * <p>
 * Fields:
 * <ul>
 *     <li>{@code id} – unique identifier of the trace</li>
 *     <li>{@code request} – the captured HTTP request details ({@link HttpRequestData})</li>
 *     <li>{@code response} – the captured HTTP response details ({@link HttpResponseData})</li>
 *     <li>{@code durationMs} – duration of the request in milliseconds</li>
 *     <li>{@code createdAt} – timestamp when the trace was created, formatted as ISO-8601 in UTC</li>
 * </ul>
 * </p>
 *
 * <p>
 * The {@code createdAt} field is serialized using the pattern
 * {@code yyyy-MM-dd'T'HH:mm:ss.SSSXXX} in UTC timezone.
 * </p>
 * <p>
 * Example usage:
 * <pre>{@code
 * TraceResponseDTO traceDto = new TraceResponseDTO(
 *     1L,
 *     new HttpRequestData("POST", "https://api.example.com", headers, "{\"name\":\"TorresTrace\"}", "abc123"),
 *     new HttpResponseData(200, responseHeaders, "{\"status\":\"ok\"}", null),
 *     250L,
 *     Instant.now()
 * );
 * }</pre>
 * <p>
 * Typically used in API responses or admin dashboards to display
 * recorded traces for monitoring and replay purposes.
 * </p>
 *
 * @author r-jay.carl.torres
 * @since v1.0.0
 */
public record TraceResponseDTO(
        Long id,
        HttpRequestData request,
        HttpResponseData response,
        Long durationMs,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX", timezone = "UTC")
        Instant createdAt
) implements TraceDTO {
}
