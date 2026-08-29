package dev.masanting.rjaycarl.torrestrace.util;

import dev.masanting.rjaycarl.torrestrace.dto.HttpRequestData;
import dev.masanting.rjaycarl.torrestrace.dto.HttpResponseData;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Utility class for extracting HTTP request and response data.
 * <p>
 * Provides methods to convert {@link HttpServletRequest} and {@link HttpServletResponseWrapper}
 * into structured {@link HttpRequestData} and {@link HttpResponseData} records,
 * as well as helper methods for reading headers and body content.
 * </p>
 * <p>
 * All methods are static, and the class cannot be instantiated.
 * </p>
 *
 * @author r-jay.carl.torres
 * @see HttpRequestData
 * @see HttpResponseData
 * @since v1.0.0
 */
public class HttpUtil {

    /**
     * Private constructor to prevent instantiation of this utility class
     */
    private HttpUtil() {
    }

    /**
     * Extracts HTTP request data from a servlet request into a {@link HttpRequestData} record.
     *
     * @param request the {@link HttpServletRequest} to extract from
     * @param body    the request body as a {@link String}
     * @return a {@link HttpRequestData} containing method, URL, headers, body, and correlation ID
     */
    @Contract("_, _ -> new")
    public static @NotNull HttpRequestData extractRequest(@NotNull HttpServletRequest request, String body) {
        String url = request.getRequestURL().toString();
        if (request.getQueryString() != null && !request.getQueryString().isBlank()) {
            url += "?" + request.getQueryString();
        }

        return new HttpRequestData(request.getMethod(), url, headersToMap(request), body, request.getHeader("X-Correlation-Id"));
    }

    /**
     * Extracts HTTP response data from a servlet response into a {@link HttpResponseData} record.
     *
     * @param responseWrapper the {@link HttpServletResponseWrapper} to extract from
     * @param body            the response body as a {@link String}
     * @param ex              any exception that occurred during request processing (nullable)
     * @return a {@link HttpResponseData} containing status, headers, body, and error message
     */
    @Contract("_, _, _ -> new")
    public static @NotNull HttpResponseData extractResponse(@NotNull HttpServletResponseWrapper responseWrapper, String body, Throwable ex) {
        return new HttpResponseData(responseWrapper.getStatus(), headersToMap(responseWrapper), body, ex != null ? ex.getMessage() : null);
    }

    /**
     * Converts all headers from an {@link HttpServletRequest} into a {@link Map}.
     *
     * @param request the request whose headers are extracted
     * @return a map of header names to values; empty map if request is null
     */
    public static Map<String, String> headersToMap(HttpServletRequest request) {
        if (request == null) return Collections.emptyMap();
        return Collections.list(request.getHeaderNames())
                .stream()
                .collect(Collectors.toMap(h -> h, request::getHeader));
    }

    /**
     * Converts all headers from an {@link HttpServletResponse} into a {@link Map}.
     *
     * @param response the response whose headers are extracted
     * @return a map of header names to values; empty map if response is null
     */
    public static Map<String, String> headersToMap(HttpServletResponse response) {
        if (response == null) return Collections.emptyMap();
        return response.getHeaderNames()
                .stream()
                .collect(Collectors.toMap(h -> h, response::getHeader));
    }

    /**
     * Reads the entire body content from a {@link BufferedReader}.
     *
     * @param reader the {@link BufferedReader} to read from
     * @return the content as a single string; empty string if reader is null
     * @throws IOException if an I/O error occurs while reading
     */
    public static String extractBody(BufferedReader reader) throws IOException {
        if (reader == null) return "";
        return reader.lines()
                .map(String::strip)
                .filter(line -> !line.isBlank())
                .collect(Collectors.joining(System.lineSeparator()));

    }

}
