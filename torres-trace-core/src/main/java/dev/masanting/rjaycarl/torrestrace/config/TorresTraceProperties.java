package dev.masanting.rjaycarl.torrestrace.config;

import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.List;

/**
 * Configuration properties for the TorresTrace framework.
 * <p>
 * These properties control the global behavior of HTTP request and response
 * tracing, including enablement, path exclusions, and payload capture limits.
 * </p>
 *
 * <p>
 * All properties are prefixed with {@code torres-trace} and can be configured
 * via {@code application.yml}, {@code application.properties}, or environment
 * variables.
 * </p>
 *
 * <p><b>Example configuration:</b></p>
 * <pre>
 * {@code
 * torres-trace:
 *   enabled: true
 *   annotation-required: false
 *   exclude-paths:
 *     - /actuator/**
 *     - /health
 *   redacted-headers:
 *     - Authorization
 *     - Cookie
 *   redacted-json-fields:
 *     - password
 *     - accessToken
 *   max-payload-size: 1048576
 *   storage-mode: auto
 *   json-storage-file: ./torres-trace-data/traces.json
 *   file-storage-directory: ./torres-trace-data/traces
 *   replay-allowed-hosts:
 *     - test-api.example.internal
 *   openapi:
 *     expose: false
 * }
 * </pre>
 *
 * @author r-jay.carl.torres
 * @since v1.0.0
 */
@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "torres-trace")
public class TorresTraceProperties {

    /**
     * Flag indicating whether TorresTrace is enabled globally.
     * <p>
     * When set to {@code false}, all tracing logic is bypassed and no
     * request or response data will be captured.
     * </p>
     */
    private boolean enabled = true;

    /**
     * Requires {@code @EnableTorresTrace} on controllers/methods before a request is recorded.
     * <p>
     * When {@code false}, all eligible requests are traced (subject to exclusions and other flags).
     * When {@code true}, only handlers explicitly annotated with {@code @EnableTorresTrace} are traced.
     * </p>
     */
    private boolean annotationRequired = false;

    /**
     * List of Ant-style URL path patterns to exclude from tracing.
     * <p>
     * Common use cases include health checks, actuator endpoints,
     * and internal infrastructure routes.
     * </p>
     */
    private List<String> excludePaths = List.of();

    /**
     * Header names whose values must be masked before a trace is persisted.
     * Matching is case-insensitive.
     */
    private List<String> redactedHeaders = List.of(
            "Authorization",
            "Cookie",
            "Set-Cookie",
            "Proxy-Authorization",
            "X-API-Key",
            "X-Auth-Token"
    );

    /**
     * JSON field names whose values must be masked before a trace is persisted.
     * Matching is case-insensitive at every nesting level.
     */
    private List<String> redactedJsonFields = List.of(
            "password",
            "access_token",
            "refresh_token",
            "token",
            "api_key",
            "secret"
    );

    /**
     * Host names that replay operations are permitted to contact.
     * An empty list disables replay to prevent outbound requests to untrusted targets.
     */
    private List<String> replayAllowedHosts = List.of();

    /**
     * Storage backend to use for trace persistence.
     * <p>
     * {@link StorageMode#AUTO} uses JPA when available, otherwise falls back to no-op.
     * </p>
     */
    private StorageMode storageMode = StorageMode.AUTO;

    /**
     * Path for single-file JSON storage mode.
     */
    private String jsonStorageFile = "./torres-trace-data/traces.json";

    /**
     * Directory path for file-per-trace storage mode.
     */
    private String fileStorageDirectory = "./torres-trace-data/traces";

    /**
     * OpenAPI/Swagger integration settings.
     */
    private OpenApiProperties openapi = new OpenApiProperties();

    /**
     * Maximum payload size (in bytes) allowed for request and response
     * body capture.
     * <p>
     * Payloads exceeding this size may be truncated or skipped to
     * prevent excessive memory usage.
     * </p>
     */
    @Min(0)
    private int maxPayloadSize = 1024 * 1024;

    @Getter
    @Setter
    public static class OpenApiProperties {

        /**
         * Controls whether TorresTrace endpoints are included in generated OpenAPI docs.
         * <p>
         * This is disabled by default so a consumer's Swagger setup only documents
         * its own endpoints unless explicitly enabled.
         * </p>
         */
        private boolean expose = false;
    }

}
