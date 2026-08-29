package dev.masanting.rjaycarl.torrestrace.domain;

import dev.masanting.rjaycarl.torrestrace.dto.HttpRequestData;
import dev.masanting.rjaycarl.torrestrace.dto.HttpResponseData;
import dev.masanting.rjaycarl.torrestrace.util.JsonUtils;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.Instant;

/**
 * Entity representing a recorded HTTP trace for TorresTrace.
 * <p>
 * Stores serialized request and response data, execution duration,
 * and inherits auditing information (createdBy, createdDate, etc.)
 * from {@link AbstractAuditingEntity}.
 * </p>
 *
 * <p>
 * Each trace captures:
 * <ul>
 *     <li>HTTP request data ({@link #requestDataJson})</li>
 *     <li>HTTP response data ({@link #responseDataJson})</li>
 *     <li>Execution duration in milliseconds ({@link #durationMs})</li>
 * </ul>
 * </p>
 *
 * <p>
 * This entity is stored in the {@code torres_trace} table with a
 * primary key {@code id} generated automatically.
 * </p>
 *
 * <p>
 * Note: The request and response fields are serialized as JSON strings.
 * For convenience, the class provides a constructor that accepts
 * {@link HttpRequestData} and {@link HttpResponseData} objects
 * and serializes them internally.
 * </p>
 * <p>
 * Example usage:
 * <pre>{@code
 * TraceEntity trace = new TraceEntity(requestData, responseData, 250L, Instant.now());
 * traceRepository.save(trace);
 * }</pre>
 * </p>
 *
 * <p>
 * Inherits auditing properties such as {@code createdBy}, {@code createdDate},
 * {@code lastModifiedBy}, and {@code lastModifiedDate} from {@link AbstractAuditingEntity}.
 * </p>
 *
 * @author r-jay.carl.torres
 * @since v1.0.0
 */
@Entity
@Table(name = "torres_trace")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class TraceEntity extends AbstractAuditingEntity {

    /**
     * Primary key of the trace entity.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Serialized HTTP request data in JSON format.
     * Cannot be null.
     */
    @Column(name = "request_data", columnDefinition = "TEXT", nullable = false)
    private String requestDataJson;

    /**
     * Serialized HTTP response data in JSON format.
     * Cannot be null.
     */
    @Column(name = "response_data", columnDefinition = "TEXT", nullable = false)
    private String responseDataJson;

    /**
     * Duration of the HTTP request in milliseconds.
     */
    @Column(name = "duration_ms", nullable = false)
    private Long durationMs;

    /**
     * Convenience constructor that accepts request and response DTOs
     * and serializes them to JSON internally.
     *
     * @param requestData  the HTTP request data to serialize
     * @param responseData the HTTP response data to serialize
     * @param durationMs   the duration of the request in milliseconds
     * @param createdAt    the creation timestamp
     */
    public TraceEntity(HttpRequestData requestData, HttpResponseData responseData, Long durationMs, Instant createdAt) {
        this.requestDataJson = requestData != null ? JsonUtils.toJson(requestData) : "{}";
        this.responseDataJson = responseData != null ? JsonUtils.toJson(responseData) : "{}";
        this.durationMs = durationMs;
        this.setCreatedDate(createdAt);
    }

}
