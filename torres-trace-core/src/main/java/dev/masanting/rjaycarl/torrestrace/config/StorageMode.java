package dev.masanting.rjaycarl.torrestrace.config;

/**
 * Supported storage backends for TorresTrace.
 *
 * @author r-jay.carl.torres
 * @since v1.0.0
 */
public enum StorageMode {
    /**
     * Use JPA when available; otherwise fallback to no-op storage.
     */
    AUTO,
    /**
     * Force JPA-backed storage.
     */
    JPA,
    /**
     * Disable persistence.
     */
    NONE,
    /**
     * Persist all traces in a single JSON file.
     */
    JSON_FILE,
    /**
     * Persist one JSON file per trace in a directory.
     */
    FILE_DIRECTORY
}
