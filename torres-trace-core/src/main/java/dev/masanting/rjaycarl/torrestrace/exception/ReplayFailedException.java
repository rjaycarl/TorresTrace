package dev.masanting.rjaycarl.torrestrace.exception;

import dev.masanting.rjaycarl.torrestrace.dto.ErrorResponseDTO;
import lombok.Getter;

/**
 * Exception thrown when a replay of a captured HTTP trace fails.
 * <p>
 * Contains the {@code traceId} of the trace that failed to replay,
 * along with an optional message and cause.
 * </p>
 *
 * <p>
 * This exception is typically handled by {@link GlobalExceptionHandler},
 * which converts it into a 500 Internal Server Error response with a
 * structured {@link ErrorResponseDTO}.
 * </p>
 * <p>
 * Example usage:
 * <pre>{@code
 * if (!replayService.replay(traceEntity)) {
 *     throw new ReplayFailedException(traceEntity.getId(), "Replay failed due to timeout");
 * }
 * }</pre>
 * </p>
 *
 * @author r-jay.carl.torres
 * @since v1.0.0
 */
@Getter
public class ReplayFailedException extends RuntimeException {

    /**
     * The ID of the trace that failed to replay.
     */
    private final Long traceId;

    /**
     * Constructs a new ReplayFailedException with the specified trace ID, message, and cause.
     *
     * @param traceId the ID of the trace
     * @param message the detail message
     * @param cause   the root cause
     */
    public ReplayFailedException(Long traceId, String message, Throwable cause) {
        super(message, cause);
        this.traceId = traceId;
    }

    /**
     * Constructs a new ReplayFailedException with the specified trace ID and message.
     *
     * @param traceId the ID of the trace
     * @param message the detail message
     */
    public ReplayFailedException(Long traceId, String message) {
        super(message);
        this.traceId = traceId;
    }

}
