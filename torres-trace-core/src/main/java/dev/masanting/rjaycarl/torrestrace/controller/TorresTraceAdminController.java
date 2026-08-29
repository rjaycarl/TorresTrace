package dev.masanting.rjaycarl.torrestrace.controller;

import dev.masanting.rjaycarl.torrestrace.domain.TraceEntity;
import dev.masanting.rjaycarl.torrestrace.dto.StatusCountDTO;
import dev.masanting.rjaycarl.torrestrace.dto.TopUrlDTO;
import dev.masanting.rjaycarl.torrestrace.dto.TraceResponseDTO;
import dev.masanting.rjaycarl.torrestrace.dto.TraceStatsDTO;
import dev.masanting.rjaycarl.torrestrace.exception.TraceNotFoundException;
import dev.masanting.rjaycarl.torrestrace.mapper.TraceMapper;
import dev.masanting.rjaycarl.torrestrace.service.InspectionService;
import dev.masanting.rjaycarl.torrestrace.service.ReplayService;
import dev.masanting.rjaycarl.torrestrace.service.TraceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller providing administrative endpoints for TorresTrace.
 * <p>
 * Allows inspection, replay, and management of recorded HTTP traces,
 * as well as statistics on trace activity.
 * </p>
 * <p>
 * Base path: <code>/api/v1/torres-trace/admin</code>
 * </p>
 *
 * @author r-jay.carl.torres
 * @since v1.0.0
 */
@RestController
@RequestMapping("/api/v1/torres-trace/admin")
@RequiredArgsConstructor
public class TorresTraceAdminController {

    private final ReplayService replayService;
    private final InspectionService inspectionService;
    private final TraceMapper traceMapper;
    private final TraceService traceService;

    /**
     * Lists recorded traces with optional filters.
     *
     * @param url      HTTP request URL to filter (optional)
     * @param method   HTTP method to filter (optional)
     * @param status   HTTP response status to filter (optional)
     * @param pageable pagination information
     * @return a page of {@link TraceResponseDTO} representing the traces
     */
    @Operation(summary = "List recorded traces",
            description = "Returns a paginated list of traces, optionally filtered by URL, HTTP method, or response status.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Traces retrieved successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/traces")
    public Page<TraceResponseDTO> listTraces(@RequestParam(required = false) String url,
                                             @RequestParam(required = false) String method,
                                             @RequestParam(required = false) Integer status,
                                             Pageable pageable) {
        return traceService.findTraces(url, method, status, pageable)
                .map(traceMapper::toDto);
    }

    /**
     * Replays a recorded trace by ID.
     *
     * @param id the ID of the trace to replay
     * @return a ResponseEntity with the replay result message
     * @throws TraceNotFoundException if the trace with the given ID does not exist
     */
    @Operation(summary = "Replay a recorded trace",
            description = "Replays the HTTP request/response captured by the trace with the given ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Trace replayed successfully"),
            @ApiResponse(responseCode = "404", description = "Trace not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/{id}/replay")
    public ResponseEntity<String> replayTrace(@PathVariable Long id) {
        TraceEntity traceEntity = traceService.findTrace(id)
                .orElseThrow(() -> new TraceNotFoundException(id));
        return replayService.replay(traceEntity);
    }

    /**
     * Deletes a specific trace by ID.
     *
     * @param id the ID of the trace to delete
     * @return a ResponseEntity with no content
     * @throws TraceNotFoundException if the trace does not exist
     */
    @Operation(summary = "Delete a specific trace",
            description = "Deletes the trace with the given ID from storage.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Trace deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Trace not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTrace(@PathVariable Long id) {
        traceService.deleteTrace(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Deletes all recorded traces.
     *
     * @return a ResponseEntity with no content
     */
    @Operation(summary = "Clear all traces",
            description = "Deletes all stored traces from the system.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "All traces deleted successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @DeleteMapping
    public ResponseEntity<Void> clearAllTraces() {
        traceService.deleteAllTraces();
        return ResponseEntity.noContent().build();
    }

    /**
     * Returns a count of traces grouped by HTTP status.
     *
     * @return a map where keys are HTTP status codes and values are counts
     */
    @Operation(summary = "Get trace count by HTTP status",
            description = "Returns a map where the keys are HTTP status codes and the values are counts of traces with that status.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Status statistics retrieved successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/stats/status")
    public List<StatusCountDTO> statusStats() {
        return inspectionService.countByStatus().entrySet().stream()
                .map(e -> new StatusCountDTO(e.getKey(), e.getValue()))
                .toList();
    }

    /**
     * Returns the average duration of all recorded traces in milliseconds.
     *
     * @return average trace duration in ms
     */
    @Operation(summary = "Get average trace duration",
            description = "Returns the average duration (in milliseconds) of all recorded traces.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Average duration calculated successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/stats/average-duration")
    public double avgDuration() {
        return inspectionService.averageDurationMs();
    }

    /**
     * Returns the most frequently called URLs.
     *
     * @param topN number of top URLs to return (default 5)
     * @return a list of URL to call count
     */
    @Operation(summary = "Get most called URLs",
            description = "Returns a map of the top N most frequently called URLs and their call counts.",
            parameters = {
                    @Parameter(name = "topN", description = "Number of top URLs to return", required = false)
            })
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Top URLs retrieved successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/stats/top-urls")
    public List<TopUrlDTO> topUrls(@RequestParam(defaultValue = "5") int topN) {
        return inspectionService.mostCalledUrls(topN).entrySet().stream()
                .limit(topN)
                .map(e -> new TopUrlDTO(e.getKey(), e.getValue()))
                .toList();
    }

    /**
     * Returns aggregated statistics for traces.
     *
     * @param topUrlsLimit number of top URLs to include in stats
     * @return combined trace statistics payload
     */
    @Operation(summary = "Get aggregated trace statistics",
            description = "Returns total traces, status counts, average duration, and top called URLs.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Aggregated stats retrieved successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/stats")
    public TraceStatsDTO stats(@RequestParam(defaultValue = "5") int topUrlsLimit) {
        return inspectionService.aggregateStats(topUrlsLimit);
    }

}
