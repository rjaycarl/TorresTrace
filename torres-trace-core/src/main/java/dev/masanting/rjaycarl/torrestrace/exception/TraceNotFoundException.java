package dev.masanting.rjaycarl.torrestrace.exception;

import dev.masanting.rjaycarl.torrestrace.dto.ErrorResponseDTO;
import lombok.Getter;

/**
 * Exception thrown when a requested HTTP trace cannot be found.
 * <p>
 * Contains the {@code traceId} of the missing trace.
 * </p>
 *
 * <p>
 * This exception is typically handled by {@link GlobalExceptionHandler},
 * which converts it into a 404 Not Found response with a structured
 * {@link ErrorResponseDTO}.
 * </p>
 * <p>
 * Example usage:
 * <pre>{@code
 * TraceEntity trace = traceRepository.findById(traceId)
 *     .orElseThrow(() -> new TraceNotFoundException(traceId));
 * }</pre>
 *
 * <p>
 * The exception message automatically includes the missing trace ID.
 * </p>
 *
 * @author r-jay.carl.torres
 * @since v1.0.0
 */
@Getter
public class TraceNotFoundException extends RuntimeException {

    /**
     * The ID of the trace that was not found.
     */
    private final Long traceId;

    /**
     * Constructs a new TraceNotFoundException with the specified trace ID.
     *
     * @param traceId the ID of the missing trace
     */
    public TraceNotFoundException(Long traceId) {
        super("Trace with ID " + traceId + " not found");
        this.traceId = traceId;
    }

}
