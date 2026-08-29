package dev.masanting.rjaycarl.torrestrace.mapper;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.masanting.rjaycarl.torrestrace.domain.TraceEntity;
import dev.masanting.rjaycarl.torrestrace.dto.HttpRequestData;
import dev.masanting.rjaycarl.torrestrace.dto.HttpResponseData;
import dev.masanting.rjaycarl.torrestrace.dto.TraceResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Mapper component that converts {@link TraceEntity} instances into {@link TraceResponseDTO} objects.
 * <p>
 * This is used to transform the persisted trace data into a format suitable for API responses,
 * deserializing the stored JSON request and response payloads into {@link HttpRequestData} and
 * {@link HttpResponseData}.
 * </p>
 *
 * <p>
 * Example usage:
 * <pre>{@code
 * TraceResponseDTO dto = traceMapper.toDto(traceEntity);
 * }</pre>
 * </p>
 *
 * <p>
 * Note: If deserialization of the JSON payload fails, a {@link RuntimeException} is thrown.
 * </p>
 *
 * <p>
 * The mapper relies on {@link ObjectMapper} to handle JSON conversion.
 * </p>
 *
 * @author r-jay.carl.torres
 * @see TraceEntity
 * @see TraceResponseDTO
 * @see HttpRequestData
 * @see HttpResponseData
 * @since v1.0.0
 */
@Component
@RequiredArgsConstructor
public class TraceMapper {

    private final ObjectMapper objectMapper;

    /**
     * Converts a {@link TraceEntity} to a {@link TraceResponseDTO}.
     *
     * @param entity the {@link TraceEntity} to convert
     * @return the corresponding {@link TraceResponseDTO} with deserialized request and response data
     * @throws RuntimeException if JSON deserialization fails
     */
    public TraceResponseDTO toDto(TraceEntity entity) {
        try {
            HttpRequestData requestData = objectMapper.readValue(entity.getRequestDataJson(), HttpRequestData.class);
            HttpResponseData responseData = objectMapper.readValue(entity.getResponseDataJson(), HttpResponseData.class);

            return new TraceResponseDTO(entity.getId(), requestData, responseData, entity.getDurationMs(), entity.getCreatedDate());
        } catch (Exception e) {
            throw new RuntimeException("Failed to map TraceEntity to DTO", e);
        }
    }
}