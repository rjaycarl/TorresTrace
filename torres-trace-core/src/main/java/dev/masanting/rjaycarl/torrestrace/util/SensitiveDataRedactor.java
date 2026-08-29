package dev.masanting.rjaycarl.torrestrace.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import dev.masanting.rjaycarl.torrestrace.dto.HttpRequestData;
import dev.masanting.rjaycarl.torrestrace.dto.HttpResponseData;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.regex.Pattern;

/**
 * Masks configured sensitive header values and JSON fields before trace data is persisted.
 *
 * @author r-jay.carl.torres
 * @since v1.0.0
 */
public final class SensitiveDataRedactor {

    public static final String REDACTED_VALUE = "***REDACTED***";

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final Set<String> DEFAULT_SENSITIVE_HEADERS = Set.of(
            "authorization",
            "cookie",
            "set-cookie",
            "proxy-authorization",
            "x-api-key",
            "x-auth-token"
    );
    private static final Set<String> DEFAULT_SENSITIVE_JSON_FIELDS = Set.of(
            "password",
            "access_token",
            "refresh_token",
            "token",
            "api_key",
            "secret"
    );

    private SensitiveDataRedactor() {
    }

    public static HttpRequestData redact(HttpRequestData request,
                                         List<String> redactedHeaders,
                                         List<String> redactedJsonFields) {
        if (request == null) {
            return null;
        }
        return new HttpRequestData(
                request.method(),
                request.url(),
                redactHeaders(request.headers(), redactedHeaders),
                redactJsonBody(request.body(), redactedJsonFields),
                request.correlationId()
        );
    }

    public static HttpResponseData redact(HttpResponseData response,
                                          List<String> redactedHeaders,
                                          List<String> redactedJsonFields) {
        if (response == null) {
            return null;
        }
        return new HttpResponseData(
                response.responseStatus(),
                redactHeaders(response.headers(), redactedHeaders),
                redactJsonBody(response.body(), redactedJsonFields),
                response.errorMessage()
        );
    }

    public static boolean isSensitiveHeader(String headerName) {
        return headerName != null && DEFAULT_SENSITIVE_HEADERS.contains(headerName.toLowerCase(Locale.ROOT));
    }

    public static boolean isRedactedValue(String value) {
        return REDACTED_VALUE.equals(value);
    }

    private static Map<String, String> redactHeaders(Map<String, String> headers, List<String> redactedHeaders) {
        if (headers == null || headers.isEmpty()) {
            return Map.of();
        }

        Set<String> configuredHeaders = redactedHeaders == null ? Set.of() : redactedHeaders.stream()
                .filter(header -> header != null && !header.isBlank())
                .map(header -> header.toLowerCase(Locale.ROOT))
                .collect(Collectors.toUnmodifiableSet());

        Map<String, String> maskedHeaders = new LinkedHashMap<>();
        headers.forEach((name, value) -> maskedHeaders.put(
                name,
                name != null && (isSensitiveHeader(name) || configuredHeaders.contains(name.toLowerCase(Locale.ROOT)))
                        ? REDACTED_VALUE
                        : value
        ));
        return maskedHeaders;
    }

    private static String redactJsonBody(String body, List<String> redactedJsonFields) {
        if (body == null || body.isBlank()) {
            return body;
        }

        try {
            JsonNode root = OBJECT_MAPPER.readTree(body);
            if (root == null) {
                return body;
            }
            redactJsonFields(root, fieldNames(redactedJsonFields));
            return OBJECT_MAPPER.writeValueAsString(root);
        } catch (JsonProcessingException ignored) {
            return redactKeyValueBody(body, fieldNames(redactedJsonFields));
        }
    }

    private static Set<String> fieldNames(List<String> redactedJsonFields) {
        Stream<String> configuredFields = redactedJsonFields == null ? Stream.empty() : redactedJsonFields.stream();
        return Stream.concat(DEFAULT_SENSITIVE_JSON_FIELDS.stream(), configuredFields
                        .filter(field -> field != null && !field.isBlank())
                        .map(field -> field.toLowerCase(Locale.ROOT)))
                .collect(Collectors.toUnmodifiableSet());
    }

    private static String redactKeyValueBody(String body, Set<String> fieldNames) {
        String redacted = body;
        for (String fieldName : fieldNames) {
            Pattern parameter = Pattern.compile(
                    "(?i)(\\b" + Pattern.quote(fieldName) + "\\b\\s*[=:]\\s*)(\"[^\"]*\"|[^&;,\\s}]+)"
            );
            redacted = parameter.matcher(redacted).replaceAll("$1" + REDACTED_VALUE);
        }
        return redacted;
    }

    private static void redactJsonFields(JsonNode node, Set<String> fieldNames) {
        if (node.isObject()) {
            ObjectNode object = (ObjectNode) node;
            object.fields().forEachRemaining(entry -> {
                if (fieldNames.contains(entry.getKey().toLowerCase(Locale.ROOT))) {
                    object.set(entry.getKey(), TextNode.valueOf(REDACTED_VALUE));
                } else {
                    redactJsonFields(entry.getValue(), fieldNames);
                }
            });
        } else if (node.isArray()) {
            node.forEach(element -> redactJsonFields(element, fieldNames));
        }
    }
}
