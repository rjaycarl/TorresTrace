package dev.masanting.rjaycarl.torrestrace.controller;

import dev.masanting.rjaycarl.torrestrace.dto.TraceResponseDTO;
import dev.masanting.rjaycarl.torrestrace.mapper.TraceMapper;
import dev.masanting.rjaycarl.torrestrace.service.ReplayService;
import dev.masanting.rjaycarl.torrestrace.service.TraceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller exposing basic TorresTrace endpoints.
 * <p>
 * Provides access to stored traces and supports replaying a specific trace.
 * </p>
 * <p>
 * Base path: <code>/api/v1/torres-trace</code>
 * </p>
 *
 * <p>
 * This controller is intended for programmatic access or lightweight admin usage.
 * For full administrative features (filtering, stats, replay), use
 * {@link TorresTraceAdminController}.
 * </p>
 *
 * @author r-jay.carl.torres
 * @since v1.0.0
 */
@RestController
@RequestMapping("/api/v1/torres-trace")
@RequiredArgsConstructor
public class TorresTraceController {

    private final ReplayService replayService;
    private final TraceMapper traceMapper;
    private final TraceService traceService;

    /**
     * Retrieves all stored traces.
     *
     * @return a list of mapped trace responses
     */
    @Operation(summary = "Get all traces",
            description = "Returns a list of all recorded traces in the system.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Traces retrieved successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping
    public List<TraceResponseDTO> getAllTraces() {
        return traceService.findAllTraces().stream()
                .map(traceMapper::toDto)
                .toList();
    }

    /**
     * Retrieves a specific trace by ID.
     *
     * @param id the ID of the trace to retrieve
     * @return a {@link ResponseEntity} containing a mapped trace response if found,
     * or 404 Not Found if the trace does not exist
     */
    @Operation(summary = "Get a specific trace",
            description = "Retrieves the trace with the given ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Trace retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Trace not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/{id}")
    public ResponseEntity<TraceResponseDTO> getTrace(@PathVariable Long id) {
        return traceService.findTrace(id)
                .map(traceMapper::toDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Replays a specific trace by ID.
     *
     * @param id the ID of the trace to replay
     * @return a {@link ResponseEntity} containing the replay result message,
     * or 404 Not Found if the trace does not exist
     */
    @Operation(summary = "Replay a trace",
            description = "Replays the HTTP request/response captured by the trace with the given ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Trace replayed successfully"),
            @ApiResponse(responseCode = "404", description = "Trace not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/{id}/replay")
    public ResponseEntity<String> replayTrace(@PathVariable Long id) {
        return traceService.findTrace(id)
                .map(traceEntity -> {
                    ResponseEntity<String> response = replayService.replay(traceEntity);
                    return ResponseEntity.status(response.getStatusCode())
                            .body(response.getBody());
                })
                .orElseGet(() -> ResponseEntity.status(404).body("Trace not found"));
    }

}
