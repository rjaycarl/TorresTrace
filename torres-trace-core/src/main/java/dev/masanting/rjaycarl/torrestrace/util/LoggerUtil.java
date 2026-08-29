package dev.masanting.rjaycarl.torrestrace.util;

import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

/**
 * Utility class for logging TorresTrace HTTP requests and responses.
 * <p>
 * Provides consistent logging methods for tracing HTTP request/response events and errors.
 * This class is a {@link UtilityClass}, so all methods are static and the class cannot be instantiated.
 * </p>
 * <p>
 * Log messages include optional correlation IDs, HTTP methods, URLs, status codes, and execution duration.
 * </p>
 * <p>
 * Example usage:
 * <pre>{@code
 * LoggerUtil.logTrace("abc123", "GET", "/api/test", 200, 123);
 * LoggerUtil.logTraceError("abc123", "POST", "/api/test", new RuntimeException("failed"));
 * }</pre>
 *
 * @author r-jay.carl.torres
 * @since v1.0.0
 */
@UtilityClass
@Slf4j
public class LoggerUtil {

    /**
     * Logs HTTP trace information in a standardized format.
     *
     * @param correlationId optional correlation ID to track the request; may be null
     * @param method        HTTP method (e.g., GET, POST)
     * @param url           request URL
     * @param status        HTTP response status code
     * @param durationMs    duration in milliseconds to process the request
     */
    public static void logTrace(String correlationId, String method, String url, int status, long durationMs) {
        if (correlationId != null) {
            log.info("[TorresTrace][{}] {} -> {} status={} [{}ms]", correlationId, method, url, status, durationMs);
        } else {
            log.info("[TorresTrace] {} -> {} status={} [{}ms]", method, url, status, durationMs);
        }
    }

    /**
     * Logs an exception that occurred during request processing along with contextual HTTP information.
     *
     * @param correlationId optional correlation ID; may be null
     * @param method        HTTP method of the request
     * @param url           request URL
     * @param ex            the exception that occurred
     */
    public static void logTraceError(String correlationId, String method, String url, Exception ex) {
        if (correlationId != null) {
            log.error("[TorresTrace][{}] {} -> {} ERROR: {}", correlationId, method, url, ex.getMessage(), ex);
        } else {
            log.error("[TorresTrace] {} -> {} ERROR: {}", method, url, ex.getMessage(), ex);
        }
    }
}
