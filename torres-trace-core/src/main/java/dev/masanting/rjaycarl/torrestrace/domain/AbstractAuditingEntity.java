package dev.masanting.rjaycarl.torrestrace.domain;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

/**
 * Base class for entities that require auditing of creation and modification metadata.
 * <p>
 * This abstract class provides standard auditing fields for:
 * <ul>
 *     <li>Who created the entity ({@code createdBy})</li>
 *     <li>When the entity was created ({@code createdDate})</li>
 *     <li>Who last modified the entity ({@code lastModifiedBy})</li>
 *     <li>When the entity was last modified ({@code lastModifiedDate})</li>
 * </ul>
 * </p>
 *
 * <p>
 * The auditing fields are automatically populated by Spring Data JPA's
 * {@link org.springframework.data.jpa.domain.support.AuditingEntityListener}.
 * Entities extending this class must be annotated with {@link jakarta.persistence.Entity}
 * or {@link MappedSuperclass}.
 * </p>
 *
 * <p>
 * This class uses Lombok annotations for:
 * <ul>
 *     <li>{@link lombok.Getter} / {@link lombok.Setter} – automatic getters and setters</li>
 *     <li>{@link lombok.NoArgsConstructor} / {@link lombok.AllArgsConstructor} – constructors</li>
 *     <li>{@link lombok.experimental.SuperBuilder} – builder pattern for subclasses</li>
 * </ul>
 * </p>
 *
 * <p>
 * Example usage:
 * <pre>{@code
 * @Entity
 * public class TraceEntity extends AbstractAuditingEntity {
 *     // trace-specific fields
 * }
 * }</pre>
 * </p>
 *
 * <p>
 * Note: Auditing requires Spring Data JPA auditing to be enabled, e.g.,
 * {@code @EnableJpaAuditing} in a configuration class.
 * </p>
 *
 * @author r-jay.carl.torres
 * @since v1.0.0
 */
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public abstract class AbstractAuditingEntity {

    /**
     * User who created the entity.
     * <p>
     * Automatically set by {@link org.springframework.data.annotation.CreatedBy}.
     * Not updatable after creation.
     * </p>
     */
    @CreatedBy
    @Column(name = "created_by", updatable = false)
    private String createdBy;

    /**
     * Timestamp when the entity was created.
     * <p>
     * Automatically set by {@link org.springframework.data.annotation.CreatedDate}.
     * Not updatable after creation.
     * </p>
     */
    @CreatedDate
    @Column(name = "created_date", updatable = false)
    private Instant createdDate;

    /**
     * User who last modified the entity.
     * <p>
     * Automatically set by {@link org.springframework.data.annotation.LastModifiedBy}.
     * </p>
     */
    @LastModifiedBy
    @Column(name = "last_modified_by")
    private String lastModifiedBy;

    /**
     * Timestamp when the entity was last modified.
     * <p>
     * Automatically set by {@link org.springframework.data.annotation.LastModifiedDate}.
     * </p>
     */
    @LastModifiedDate
    @Column(name = "last_modified_date")
    private Instant lastModifiedDate;

}
