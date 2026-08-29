package dev.masanting.rjaycarl.torrestrace.repository;

import dev.masanting.rjaycarl.torrestrace.controller.TorresTraceAdminController;
import dev.masanting.rjaycarl.torrestrace.domain.TraceEntity;
import dev.masanting.rjaycarl.torrestrace.service.TraceService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for basic CRUD operations on {@link TraceEntity}.
 * <p>
 * Extends {@link JpaRepository} to provide standard methods such as
 * {@link JpaRepository#save}, {@link JpaRepository#findById},
 * {@link JpaRepository#findAll}, {@link JpaRepository#deleteById}, etc.
 * </p>
 *
 * <p>
 * This repository is primarily used by the {@link TraceService} and
 * {@link TorresTraceAdminController} to persist and retrieve trace data.
 * </p>
 *
 * @author r-jay.carl.torres
 * @see TraceEntity
 * @see JpaRepository
 * @since v1.0.0
 */
@Repository
public interface TraceRepository extends JpaRepository<TraceEntity, Long> {
}
