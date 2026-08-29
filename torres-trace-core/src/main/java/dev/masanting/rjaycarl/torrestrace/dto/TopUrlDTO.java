package dev.masanting.rjaycarl.torrestrace.dto;

/**
 * DTO representing a URL and its invocation count in trace statistics.
 *
 * @param url   request URL
 * @param count number of times the URL was recorded
 * @author r-jay.carl.torres
 * @since v1.0.0
 */
public record TopUrlDTO(String url, long count) {
}
