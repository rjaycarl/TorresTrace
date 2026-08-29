package dev.masanting.rjaycarl.torrestrace.dto;

/**
 * DTO representing a grouped HTTP status count in trace statistics.
 *
 * @param status HTTP status code
 * @param count  number of traces with the given status
 * @author r-jay.carl.torres
 * @since v1.0.0
 */
public record StatusCountDTO(int status, long count) {
}
