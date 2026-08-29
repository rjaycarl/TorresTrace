package dev.masanting.rjaycarl.torrestrace.service;

import dev.masanting.rjaycarl.torrestrace.domain.TraceEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * No-op implementation of {@link StorageService}.
 * <p>
 * This class provides a fallback or dummy storage service that does not persist
 * any traces. All operations are either ignored or return default values.
 * </p>
 *
 * <p>
 * Useful as a fallback when persistent storage is intentionally disabled
 * or when no persistence backend is available.
 * </p>
 *
 * <p>
 * Example usage:
 * <pre>{@code
 * StorageService storage = new NoOpStorageService();
 * storage.saveTrace(trace); // trace is returned but not persisted
 * storage.findById(1L); // returns Optional.empty()
 * storage.deleteById(1L); // does nothing
 * Page<TraceEntity> emptyPage = storage.findTraces("/api", "GET", 200, Pageable.unpaged());
 * }</pre>
 * </p>
 *
 * @author r-jay.carl.torres
 * @see StorageService
 * @see TraceEntity
 * @see Page
 * @see Pageable
 * @since v1.0.0
 */
public class NoOpStorageService implements StorageService {

    /**
     * Returns the given trace entity without persisting it.
     *
     * @param traceEntity the trace to "save"
     * @return the same trace entity
     */
    @Override
    public TraceEntity saveTrace(TraceEntity traceEntity) {
        return traceEntity; // Just return it, don't save
    }

    /**
     * Always returns {@link Optional#empty()} since no traces are stored.
     *
     * @param id the ID of the trace
     * @return {@link Optional#empty()}
     */
    @Override
    public Optional<TraceEntity> findById(Long id) {
        return Optional.empty();
    }

    @Override
    public List<TraceEntity> findAll() {
        return List.of();
    }

    /**
     * Does nothing.
     *
     * @param id the ID of the trace to delete
     */
    @Override
    public void deleteById(Long id) {
        // Do nothing
    }

    /**
     * Does nothing. No traces are stored.
     */
    @Override
    public void deleteAll() {
        // Do nothing
    }

    /**
     * Always returns an empty {@link Page} since no traces are stored.
     *
     * @param url      the URL filter (ignored)
     * @param method   the HTTP method filter (ignored)
     * @param status   the HTTP status filter (ignored)
     * @param pageable the pagination information (ignored)
     * @return an empty {@link Page}
     */
    @Override
    public Page<TraceEntity> findTraces(String url, String method, Integer status, Pageable pageable) {
        return Page.empty(); // Returns an empty page safely
    }
}
