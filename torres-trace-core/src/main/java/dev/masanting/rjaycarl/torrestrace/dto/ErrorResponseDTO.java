package dev.masanting.rjaycarl.torrestrace.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.Instant;

/**
 * Data Transfer Object representing an error response for API requests.
 * <p>
 * This DTO is typically returned when an API request fails, providing
 * a standardized structure for error handling in the TorresTrace system.
 * </p>
 *
 * <p>
 * Fields:
 * <ul>
 *     <li>{@code error} – short error code or identifier</li>
 *     <li>{@code message} – human-readable error message</li>
 *     <li>{@code timestamp} – UTC timestamp when the error occurred, formatted as ISO-8601</li>
 *     <li>{@code path} – the API path where the error occurred</li>
 * </ul>
 * </p>
 *
 * <p>
 * The {@code timestamp} field is serialized using the pattern
 * {@code yyyy-MM-dd'T'HH:mm:ss.SSSXXX} in UTC timezone.
 * </p>
 * <p>
 * Example JSON response:
 * <pre>{@code
 * {
 *   "error": "AUTH_002",
 *   "message": "Invalid username or password",
 *   "timestamp": "2026-01-12T12:34:56.789Z",
 *   "path": "/api/v1/login"
 * }
 * }</pre>
 * </p>
 *
 * @author r-jay.carl.torres
 * @since v1.0.0
 */
public record ErrorResponseDTO(
        String error,
        String message,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX", timezone = "UTC")
        Instant timestamp,
        String path
) {
}
