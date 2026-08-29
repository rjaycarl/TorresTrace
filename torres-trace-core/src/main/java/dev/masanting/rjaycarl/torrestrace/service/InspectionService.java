package dev.masanting.rjaycarl.torrestrace.service;

import dev.masanting.rjaycarl.torrestrace.domain.TraceEntity;
import dev.masanting.rjaycarl.torrestrace.dto.TraceResponseDTO;
import dev.masanting.rjaycarl.torrestrace.dto.TraceStatsDTO;
import dev.masanting.rjaycarl.torrestrace.mapper.TraceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service for analyzing persisted HTTP trace data.
 * <p>
 * Provides statistical insights on traces such as counts by HTTP status,
 * average response durations, and most frequently called URLs.
 * </p>
 *
 * <p>
 * The service retrieves all {@link TraceEntity} records from
 * {@link StorageService}, converts them to {@link TraceResponseDTO}
 * using {@link TraceMapper}, and performs aggregations.
 * </p>
 *
 * <p>
 * Example usage:
 * <pre>{@code
 * Map<Integer, Long> statusCounts = inspectionService.countByStatus();
 * double avgDuration = inspectionService.averageDurationMs();
 * Map<String, Long> topUrls = inspectionService.mostCalledUrls(5);
 * }</pre>
 * </p>
 *
 * @author r-jay.carl.torres
 * @see StorageService
 * @see TraceMapper
 * @see TraceResponseDTO
 * @since v1.0.0
 */
@RequiredArgsConstructor
public class InspectionService {

    private final StorageService storageService;
    private final TraceMapper traceMapper;

    /**
     * Counts the number of traces grouped by HTTP response status code.
     *
     * @return a map where the key is the HTTP status and the value is the count of traces
     */
    public Map<Integer, Long> countByStatus() {
        List<TraceResponseDTO> traces = storageService.findTraces(null, null, null, Pageable.unpaged())
                .getContent().stream()
                .map(traceMapper::toDto)
                .toList();

        return traces.stream()
                .collect(Collectors.groupingBy(
                        t -> t.response().responseStatus(),
                        Collectors.counting()
                ));
    }

    /**
     * Calculates the average duration (in milliseconds) of all recorded traces.
     *
     * @return the average response duration in milliseconds, or 0 if no traces exist
     */
    public double averageDurationMs() {
        List<TraceResponseDTO> traces = storageService.findTraces(null, null, null, Pageable.unpaged())
                .getContent().stream()
                .map(traceMapper::toDto)
                .toList();

        return traces.stream()
                .mapToLong(TraceResponseDTO::durationMs)
                .average()
                .orElse(0);
    }

    /**
     * Returns the top N most frequently called URLs across all traces.
     *
     * @param topN the maximum number of URLs to return
     * @return a map where the key is the URL and the value is the number of times it was called,
     * sorted in descending order by call count
     */
    public Map<String, Long> mostCalledUrls(int topN) {
        List<TraceResponseDTO> traces = storageService.findTraces(null, null, null, Pageable.unpaged())
                .getContent().stream()
                .map(traceMapper::toDto)
                .toList();

        return traces.stream()
                .collect(Collectors.groupingBy(
                        t -> t.request().url(),
                        Collectors.counting()
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(topN)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue
                ));
    }

    /**
     * Aggregate all main trace statistics.
     */
    public TraceStatsDTO aggregateStats(int topUrlsLimit) {
        List<TraceResponseDTO> traces = storageService.findTraces(null, null, null, Pageable.unpaged())
                .getContent().stream()
                .map(traceMapper::toDto)
                .toList();

        Map<Integer, Long> statusCounts = traces.stream()
                .collect(Collectors.groupingBy(
                        t -> t.response().responseStatus(),
                        Collectors.counting()
                ));

        double avgDurationMs = traces.stream()
                .mapToLong(TraceResponseDTO::durationMs)
                .average()
                .orElse(0);

        Map<String, Long> topUrls = traces.stream()
                .collect(Collectors.groupingBy(
                        t -> t.request().url(),
                        Collectors.counting()
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(topUrlsLimit)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue
                ));

        return new TraceStatsDTO(statusCounts, avgDurationMs, topUrls);
    }
}
