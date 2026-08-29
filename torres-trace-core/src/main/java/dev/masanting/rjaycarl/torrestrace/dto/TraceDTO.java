package dev.masanting.rjaycarl.torrestrace.dto;

/**
 * Marker interface for Data Transfer Objects (DTOs) used in TorresTrace.
 * <p>
 * This sealed interface ensures that only specific DTO types are allowed
 * to represent trace data. Currently, the permitted implementations are:
 * <ul>
 *     <li>{@link TraceResponseDTO} – DTO representing a trace response</li>
 *     <li>{@link TraceRequestDTO} – DTO representing a trace request</li>
 * </ul>
 * </p>
 *
 * <p>
 * Using a sealed interface enforces strict type safety and allows
 * pattern matching and exhaustive handling of trace DTOs.
 * </p>
 *
 * <p>
 * Example usage:
 * <pre>{@code
 * TraceDTO dto = new TraceResponseDTO(...);
 * if (dto instanceof TraceResponseDTO response) {
 *     // handle response trace
 * } else if (dto instanceof TraceRequestDTO request) {
 *     // handle request trace
 * }
 * }</pre>
 * </p>
 *
 * @author r-jay.carl.torres
 * @since v1.0.0
 */
public sealed interface TraceDTO permits TraceResponseDTO, TraceRequestDTO {
}

