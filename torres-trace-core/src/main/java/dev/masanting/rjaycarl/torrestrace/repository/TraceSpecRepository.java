package dev.masanting.rjaycarl.torrestrace.repository;

import dev.masanting.rjaycarl.torrestrace.domain.TraceEntity;
import dev.masanting.rjaycarl.torrestrace.service.InspectionService;
import dev.masanting.rjaycarl.torrestrace.service.TraceService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

/**
 * Repository for CRUD operations and specification-based queries on {@link TraceEntity}.
 * <p>
 * Extends {@link JpaRepository} for basic CRUD operations and
 * {@link JpaSpecificationExecutor} for building dynamic queries using
 * {@link org.springframework.data.jpa.domain.Specification}.
 * </p>
 *
 * <p>
 * This repository is typically used by the {@link InspectionService} and
 * {@link TraceService} for advanced querying and filtering of trace data.
 * </p>
 *
 * @author r-jay.carl.torres
 * @see TraceEntity
 * @see JpaRepository
 * @see JpaSpecificationExecutor
 * @since v1.0.0
 */
@Repository
public interface TraceSpecRepository extends JpaRepository<TraceEntity, Long>, JpaSpecificationExecutor<TraceEntity> {
}
