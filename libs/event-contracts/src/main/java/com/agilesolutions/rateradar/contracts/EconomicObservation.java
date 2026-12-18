package com.agilesolutions.rateradar.contracts;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Normalized economic observation with provenance and freshness metadata.
 */
public record EconomicObservation(
        UUID eventId,
        String indicator,
        String geography,
        BigDecimal value,
        String unit,
        String currency,
        Instant observedAt,
        Instant retrievedAt,
        String source,
        Map<String, String> attributes
) {
}
