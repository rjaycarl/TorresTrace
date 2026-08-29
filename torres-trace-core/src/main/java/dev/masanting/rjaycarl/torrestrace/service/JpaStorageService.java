package dev.masanting.rjaycarl.torrestrace.service;

import dev.masanting.rjaycarl.torrestrace.domain.TraceEntity;
import dev.masanting.rjaycarl.torrestrace.exception.TraceNotFoundException;
import dev.masanting.rjaycarl.torrestrace.repository.TraceSpecRepository;
import dev.masanting.rjaycarl.torrestrace.spec.TraceSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * JPA-based implementation of {@link StorageService} for persisting and retrieving {@link TraceEntity} instances.
 * <p>
 * This service uses {@link TraceSpecRepository} to perform CRUD operations on trace records.
 * It provides transactional saving and basic retrieval/deletion methods.
 * </p>
 *
 * <p>
 * Example usage:
 * <pre>{@code
 * TraceEntity saved = jpaStorageService.saveTrace(traceEntity);
 * Optional<TraceEntity> found = jpaStorageService.findById(1L);
 * jpaStorageService.deleteById(2L);
 * jpaStorageService.deleteAll();
 * }</pre>
 * </p>
 *
 * <p>
 * Throws {@link TraceNotFoundException} when a trace is not found by ID.
 * </p>
 *
 * @author r-jay.carl.torres
 * @see TraceSpecRepository
 * @see TraceEntity
 * @see StorageService
 * @see TraceNotFoundException
 * @since v1.0.0
 */
public class JpaStorageService implements StorageService {

    private final TraceSpecRepository traceSpecRepository;

    /**
     * Constructs a {@code JpaStorageService} with the given repository.
     *
     * @param traceSpecRepository the JPA repository for trace entities
     */
    public JpaStorageService(TraceSpecRepository traceSpecRepository) {
        this.traceSpecRepository = traceSpecRepository;
    }

    /**
     * Persists a {@link TraceEntity} in the database.
     *
     * @param traceEntity the trace entity to save
     * @return the saved entity with generated ID and auditing fields populated
     */
    @Override
    @Transactional
    public TraceEntity saveTrace(TraceEntity traceEntity) {
        return traceSpecRepository.save(traceEntity);
    }

    /**
     * Retrieves a {@link TraceEntity} by its ID.
     *
     * @param id the ID of the trace
     * @return the corresponding {@link TraceEntity}
     * @throws TraceNotFoundException if no trace exists with the given ID
     */
    public Optional<TraceEntity> findById(Long id) {
        return traceSpecRepository.findById(id);
    }

    @Override
    public List<TraceEntity> findAll() {
        return traceSpecRepository.findAll();
    }

    /**
     * Deletes a {@link TraceEntity} by its ID.
     *
     * @param id the ID of the trace to delete
     * @throws TraceNotFoundException if no trace exists with the given ID
     */
    public void deleteById(Long id) {
        if (!traceSpecRepository.existsById(id)) {
            throw new TraceNotFoundException(id);
        }
        traceSpecRepository.deleteById(id);
    }

    /**
     * Deletes all traces in the database.
     */
    public void deleteAll() {
        traceSpecRepository.deleteAll();
    }

    /**
     * Finds {@link TraceEntity} records matching the given criteria using JPA specifications.
     * <p>
     * Builds a dynamic query based on optional filters:
     * <ul>
     *     <li>{@code url} – matches traces where the request URL contains the given value</li>
     *     <li>{@code method} – matches traces with the given HTTP method</li>
     *     <li>{@code status} – matches traces with the given response status code</li>
     * </ul>
     * Results are returned in a paginated format as specified by the {@link Pageable} parameter.
     * </p>
     *
     * <p>
     * Example usage:
     * <pre>{@code
     * Page<TraceEntity> traces = jpaStorageService.findTraces("/api/users", "GET", 200, PageRequest.of(0, 10));
     * }</pre>
     * </p>
     *
     * @param url      the request URL filter (nullable)
     * @param method   the HTTP method filter (nullable)
     * @param status   the HTTP response status filter (nullable)
     * @param pageable pagination and sorting information
     * @return a {@link Page} of {@link TraceEntity} matching the criteria
     * @see TraceSpecification
     * @see Specification
     * @see Pageable
     * @see TraceEntity
     */
    public Page<TraceEntity> findTraces(String url, String method, Integer status, Pageable pageable) {
        Specification<TraceEntity> spec = Specification
                .where(TraceSpecification.urlContains(url))
                .and(TraceSpecification.methodEquals(method))
                .and(TraceSpecification.statusEquals(status));

        return traceSpecRepository.findAll(spec, pageable);
    }


}
