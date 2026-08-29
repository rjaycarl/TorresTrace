package dev.masanting.rjaycarl.torrestrace.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.masanting.rjaycarl.torrestrace.domain.TraceEntity;
import dev.masanting.rjaycarl.torrestrace.dto.HttpRequestData;
import dev.masanting.rjaycarl.torrestrace.dto.HttpResponseData;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Filters and paginates traces for file-based storage implementations.
 *
 * @author r-jay.carl.torres
 * @since v1.0.0
 */
final class StorageFilterUtils {

    private StorageFilterUtils() {
    }

    static Page<TraceEntity> filter(List<TraceEntity> traces,
                                    String url,
                                    String method,
                                    Integer status,
                                    Pageable pageable,
                                    ObjectMapper objectMapper) {
        List<TraceEntity> filtered = new ArrayList<>();
        for (TraceEntity trace : traces) {
            if (matches(trace, url, method, status, objectMapper)) {
                filtered.add(trace);
            }
        }

        filtered.sort(Comparator.comparing(TraceEntity::getId, Comparator.nullsLast(Long::compareTo)).reversed());
        if (pageable.isUnpaged()) {
            return new PageImpl<>(filtered);
        }

        int start = (int) pageable.getOffset();
        if (start >= filtered.size()) {
            return new PageImpl<>(List.of(), pageable, filtered.size());
        }
        int end = Math.min(start + pageable.getPageSize(), filtered.size());
        return new PageImpl<>(filtered.subList(start, end), pageable, filtered.size());
    }

    private static boolean matches(TraceEntity trace,
                                   String url,
                                   String method,
                                   Integer status,
                                   ObjectMapper objectMapper) {
        try {
            HttpRequestData request = objectMapper.readValue(trace.getRequestDataJson(), HttpRequestData.class);
            HttpResponseData response = objectMapper.readValue(trace.getResponseDataJson(), HttpResponseData.class);

            if (url != null && !url.isBlank()) {
                String requestUrl = request.url() == null ? "" : request.url().toLowerCase(Locale.ROOT);
                if (!requestUrl.contains(url.toLowerCase(Locale.ROOT))) return false;
            }
            if (method != null && !method.isBlank()) {
                if (request.method() == null || !request.method().equalsIgnoreCase(method)) return false;
            }
            return status == null || response.responseStatus() == status;
        } catch (Exception e) {
            return false;
        }
    }
}
