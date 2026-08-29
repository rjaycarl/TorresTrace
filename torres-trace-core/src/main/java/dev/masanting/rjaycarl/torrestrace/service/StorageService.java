package dev.masanting.rjaycarl.torrestrace.service;

import dev.masanting.rjaycarl.torrestrace.domain.TraceEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * Abstraction for storing and retrieving {@link TraceEntity} objects.
 * <p>
 * Provides a common interface for different storage implementations, such as
 * JPA-backed persistence, no-op mode, and file-based storage variants.
 * </p>
 *
 * <p>
 * Implementations of this interface are responsible for:
 * <ul>
 *     <li>Saving trace entities</li>
 *     <li>Finding traces by ID</li>
 *     <li>Deleting individual traces or all traces</li>
 *     <li>Searching traces with optional filters and pagination</li>
 * </ul>
 * </p>
 *
 * <p>
 * Example usage:
 * <pre>{@code
 * StorageService storage = ...;
 * TraceEntity saved = storage.saveTrace(trace);
 * Optional<TraceEntity> found = storage.findById(saved.getId());
 * List<TraceEntity> all = storage.findAll();
 * storage.deleteById(saved.getId());
 * Page<TraceEntity> traces = storage.findTraces("/api", "GET", 200, Pageable.unpaged());
 * }</pre>
 * </p>
 *
 * @author r-jay.carl.torres
 * @see TraceEntity
 * @see Page
 * @see Pageable
 * @since v1.0.0
 */
public interface StorageService {

    /**
     * Saves a {@link TraceEntity}.
     *
     * @param traceEntity the trace to save
     * @return the saved {@link TraceEntity}, potentially with generated ID
     */
    TraceEntity saveTrace(TraceEntity traceEntity);

    /**
     * Finds a {@link TraceEntity} by its ID.
     *
     * @param id the ID of the trace
     * @return the {@link TraceEntity} if found
     */
    Optional<TraceEntity> findById(Long id);

    /**
     * Returns all stored traces.
     *
     * @return all stored traces
     */
    List<TraceEntity> findAll();

    /**
     * Deletes a {@link TraceEntity} by its ID.
     *
     * @param id the ID of the trace to delete
     * @throws RuntimeException if the trace is not found (implementation-dependent)
     */
    void deleteById(Long id);

    /**
     * Deletes all stored traces.
     */
    void deleteAll();

    /**
     * Finds traces matching the given optional criteria in a paginated format.
     * <p>
     * Parameters can be {@code null} to ignore the filter.
     * </p>
     *
     * @param url      the request URL filter (nullable)
     * @param method   the HTTP method filter (nullable)
     * @param status   the HTTP response status filter (nullable)
     * @param pageable pagination and sorting information
     * @return a {@link Page} of {@link TraceEntity} matching the criteria
     */
    Page<TraceEntity> findTraces(String url, String method, Integer status, Pageable pageable);

}