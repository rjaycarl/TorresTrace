package dev.masanting.rjaycarl.torrestrace.exception;

import dev.masanting.rjaycarl.torrestrace.dto.ErrorResponseDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;

/**
 * Global exception handler for TorresTrace API.
 * <p>
 * This {@link RestControllerAdvice} class centralizes the handling of exceptions
 * thrown during TorresTrace operations and converts them into structured
 * {@link ErrorResponseDTO} responses for clients.
 * </p>
 *
 * <p>
 * Handled exceptions:
 * <ul>
 *     <li>{@link TraceNotFoundException} – returns 404 Not Found with error code {@code TRACE_NOT_FOUND}</li>
 *     <li>{@link ReplayFailedException} – returns 500 Internal Server Error with error code {@code REPLAY_FAILED}</li>
 *     <li>{@link Exception} – fallback handler for all uncaught exceptions, returns 500 Internal Server Error</li>
 * </ul>
 * </p>
 *
 * <p>
 * Each error response contains:
 * <ul>
 *     <li>{@code error} – short error code or exception type</li>
 *     <li>{@code message} – human-readable error message</li>
 *     <li>{@code timestamp} – UTC timestamp when the error occurred</li>
 *     <li>{@code path} – URI of the request (only for uncaught exceptions)</li>
 * </ul>
 * </p>
 *
 * <p>
 * Logs are written for each handled exception using SLF4J:
 * <ul>
 *     <li>WARN for {@link TraceNotFoundException}</li>
 *     <li>ERROR for {@link ReplayFailedException} and uncaught exceptions</li>
 * </ul>
 * </p>
 * <p>
 * Example usage:
 * <pre>{@code
 * // TraceNotFoundException automatically returns 404 with structured error
 * GET /api/v1/torres-trace/999
 * Response: {
 *   "error": "TRACE_NOT_FOUND",
 *   "message": "Trace ID 999 not found",
 *   "timestamp": "2026-01-12T12:34:56.789Z",
 *   "path": null
 * }
 * }</pre>
 * </p>
 *
 * @author r-jay.carl.torres
 * @since v1.0.0
 */
@RestControllerAdvice(basePackageClasses = {
        dev.masanting.rjaycarl.torrestrace.controller.TorresTraceController.class,
        dev.masanting.rjaycarl.torrestrace.controller.TorresTraceAdminController.class
})
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Handles {@link TraceNotFoundException} and returns 404 Not Found.
     *
     * @param ex the exception instance
     * @return a {@link ResponseEntity} containing the {@link ErrorResponseDTO}
     */
    @ExceptionHandler(TraceNotFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleTraceNotFound(@NotNull TraceNotFoundException ex) {
        log.warn("[TorresTrace] Trace not found: {}", ex.getTraceId());

        ErrorResponseDTO error = new ErrorResponseDTO(
                "TRACE_NOT_FOUND",
                ex.getMessage(),
                Instant.now(),
                null
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    /**
     * Handles {@link ReplayFailedException} and returns 500 Internal Server Error.
     *
     * @param ex the exception instance
     * @return a {@link ResponseEntity} containing the {@link ErrorResponseDTO}
     */
    @ExceptionHandler(ReplayFailedException.class)
    public ResponseEntity<ErrorResponseDTO> handleReplayFailed(ReplayFailedException ex) {
        log.error("[TorresTrace ReplayFailed] Trace ID {} failed", ex.getTraceId(), ex);

        ErrorResponseDTO error = new ErrorResponseDTO(
                "REPLAY_FAILED",
                "Trace ID " + ex.getTraceId() + " replay failed: " + ex.getMessage(),
                Instant.now(),
                null
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    /**
     * Handles missing route/resource errors and returns 404 Not Found.
     *
     * @param ex      the exception instance
     * @param request the HTTP servlet request
     * @return a {@link ResponseEntity} containing the {@link ErrorResponseDTO}
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleNoResourceFound(NoResourceFoundException ex, @NotNull HttpServletRequest request) {
        ErrorResponseDTO error = new ErrorResponseDTO(
                "NOT_FOUND",
                ex.getMessage(),
                Instant.now(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    /**
     * Handles all uncaught exceptions and returns 500 Internal Server Error.
     *
     * @param ex      the exception instance
     * @param request the HTTP servlet request
     * @return a {@link ResponseEntity} containing the {@link ErrorResponseDTO}
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleAllExceptions(Exception ex, @NotNull HttpServletRequest request) {
        log.error("[TorresTrace GlobalException] Uncaught exception", ex);

        ErrorResponseDTO error = new ErrorResponseDTO(
                ex.getClass().getSimpleName(),
                ex.getMessage(),
                Instant.now(),
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(error);
    }
}
