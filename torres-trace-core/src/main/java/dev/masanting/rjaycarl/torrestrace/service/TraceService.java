package dev.masanting.rjaycarl.torrestrace.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.masanting.rjaycarl.torrestrace.domain.TraceEntity;
import dev.masanting.rjaycarl.torrestrace.dto.HttpRequestData;
import dev.masanting.rjaycarl.torrestrace.dto.HttpResponseData;
import dev.masanting.rjaycarl.torrestrace.exception.TraceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * Service for recording and querying HTTP traces.
 * <p>
 * Responsible for serializing HTTP request and response data into {@link TraceEntity},
 * persisting traces, and retrieving traces with optional filtering and pagination.
 * </p>
 *
 * <p>
 * Example usage:
 * <pre>{@code
 * TraceEntity trace = traceService.recordTrace(requestData, responseData, durationMs);
 * Page<TraceEntity> traces = traceService.findTraces("/api", "GET", 200, Pageable.unpaged());
 * }</pre>
 * </p>
 *
 * @author r-jay.carl.torres
 * @see TraceEntity
 * @see HttpRequestData
 * @see HttpResponseData
 * @see StorageService
 * @since v1.0.0
 */
@RequiredArgsConstructor
public class TraceService {

    private final StorageService storageService;
    private final ObjectMapper objectMapper;

    /**
     * Records an HTTP trace by serializing the request and response data
     * and saving it to the repository.
     *
     * @param requestData  the HTTP request data
     * @param responseData the HTTP response data
     * @param durationMs   the duration of the request in milliseconds
     * @return the persisted {@link TraceEntity}
     * @throws RuntimeException if serialization of request or response fails
     */
    public TraceEntity recordTrace(HttpRequestData requestData, HttpResponseData responseData, long durationMs) {
        try {
            TraceEntity entity = new TraceEntity();
            entity.setRequestDataJson(objectMapper.writeValueAsString(requestData));
            entity.setResponseDataJson(objectMapper.writeValueAsString(responseData));
            entity.setDurationMs(durationMs);
            return storageService.saveTrace(entity);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize trace data", e);
        }
    }

    /**
     * Finds traces using optional filters for URL, HTTP method, and status code,
     * and returns them in a paginated format.
     * <p>
     * Filters can be {@code null} to ignore that criteria.
     * </p>
     *
     * @param url      the URL to filter traces by (nullable)
     * @param method   the HTTP method to filter by (nullable)
     * @param status   the HTTP response status to filter by (nullable)
     * @param pageable pagination and sorting information
     * @return a {@link Page} of {@link TraceEntity} matching the criteria
     */
    public Page<TraceEntity> findTraces(String url, String method, Integer status, Pageable pageable) {
        return storageService.findTraces(url, method, status, pageable);
    }

    public List<TraceEntity> findAllTraces() {
        return storageService.findAll();
    }

    public Optional<TraceEntity> findTrace(Long id) {
        return storageService.findById(id);
    }

    public void deleteTrace(Long id) {
        if (storageService.findById(id).isEmpty()) {
            throw new TraceNotFoundException(id);
        }
        storageService.deleteById(id);
    }

    public void deleteAllTraces() {
        storageService.deleteAll();
    }
}
