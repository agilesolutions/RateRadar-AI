package com.agilesolutions.rateradar.mcp;

import java.time.Instant;

/**
 * Provenance metadata that should accompany externally sourced observations.
 */
public record DataProvenance(
        String provider,
        String sourceUri,
        Instant publishedAt,
        Instant retrievedAt,
        String license
) {
}
