package dev.masanting.rjaycarl.torrestrace.dto;

import java.util.Map;

/**
 * Aggregated trace statistics payload.
 *
 * @param statusCounts  grouped counts by HTTP status code
 * @param avgDurationMs average trace duration in milliseconds
 * @param topUrls       most frequently called URLs with counts
 * @author r-jay.carl.torres
 * @since v1.0.0
 */
public record TraceStatsDTO(Map<Integer, Long> statusCounts, double avgDurationMs, Map<String, Long> topUrls) {
}