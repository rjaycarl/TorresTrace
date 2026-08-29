package dev.masanting.rjaycarl.torrestrace.spec;

import dev.masanting.rjaycarl.torrestrace.domain.TraceEntity;
import jakarta.persistence.criteria.Expression;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

/**
 * Provides {@link Specification} instances for querying {@link TraceEntity} objects
 * based on HTTP request/response data stored as JSON.
 * <p>
 * Useful for filtering traces by URL, HTTP method, or response status
 * when using {@link org.springframework.data.jpa.repository.JpaSpecificationExecutor}.
 * </p>
 *
 * <p>
 * Each method returns a {@link Specification} that can be combined using {@code Specification.and()} or {@code Specification.or()}.
 * </p>
 *
 * <p>
 * Example usage:
 * <pre>{@code
 * Specification<TraceEntity> spec = Specification
 *     .where(TraceSpecification.urlContains("/api"))
 *     .and(TraceSpecification.methodEquals("GET"))
 *     .and(TraceSpecification.statusEquals(200));
 *
 * Page<TraceEntity> page = traceSpecRepository.findAll(spec, pageable);
 * }</pre>
 * </p>
 *
 * @author r-jay.carl.torres
 * @see TraceEntity
 * @see Specification
 * @since v1.0.0
 */
public class TraceSpecification {

    /**
     * Returns a specification that filters traces whose request URL contains the given string (case-insensitive).
     *
     * @param url the URL fragment to search for (nullable/blank values are ignored)
     * @return a {@link Specification} filtering by URL
     */
    @Contract(pure = true)
    public static @NotNull Specification<TraceEntity> urlContains(String url) {
        return (root, query, cb) -> {
            if (url == null || url.isBlank()) return null;
            Expression<String> expr = cb.lower(root.get("requestDataJson"));
            return cb.like(expr, "%" + url.toLowerCase(Locale.ROOT) + "%");
        };
    }

    /**
     * Returns a specification that filters traces whose HTTP method matches the given value.
     *
     * @param method the HTTP method (e.g., "GET", "POST"); nullable/blank values are ignored
     * @return a {@link Specification} filtering by HTTP method
     */
    @Contract(pure = true)
    public static @NotNull Specification<TraceEntity> methodEquals(String method) {
        return (root, query, cb) -> {
            if (method == null || method.isBlank()) return null;
            Expression<String> expr = root.get("requestDataJson");
            return cb.like(expr, "%" + "\"method\":\"" + method + "\"%");
        };
    }

    /**
     * Returns a specification that filters traces by HTTP response status code.
     *
     * @param status the HTTP response status code; {@code null} values are ignored
     * @return a {@link Specification} filtering by response status
     */
    @Contract(pure = true)
    public static @NotNull Specification<TraceEntity> statusEquals(Integer status) {
        return (root, query, cb) -> {
            if (status == null) return null;
            Expression<String> expr = root.get("responseDataJson");
            return cb.like(expr, "%" + "\"responseStatus\":" + status + "%");
        };
    }

}
