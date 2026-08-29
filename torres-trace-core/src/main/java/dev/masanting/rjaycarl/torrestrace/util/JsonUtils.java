package dev.masanting.rjaycarl.torrestrace.util;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Utility class for JSON serialization.
 * <p>
 * Provides a simple static method to convert any Java object into its JSON string representation
 * using a shared {@link ObjectMapper}.
 * </p>
 * <p>
 * This class is final and cannot be instantiated.
 * </p>
 *
 * @author r-jay.carl.torres
 * @since v1.0.0
 */
public final class JsonUtils {
    /**
     * Shared Jackson ObjectMapper instance
     */
    private static final ObjectMapper mapper = new ObjectMapper();

    /**
     * Private constructor to prevent instantiation
     */
    private JsonUtils() {
    }

    /**
     * Converts a Java object into a JSON string.
     *
     * @param obj the object to serialize
     * @return JSON string representation of the object
     * @throws RuntimeException if serialization fails
     */
    public static String toJson(Object obj) {
        try {
            return mapper.writeValueAsString(obj);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize object to JSON", e);
        }
    }
}
