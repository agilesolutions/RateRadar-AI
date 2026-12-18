package com.agilesolutions.rateradar.contracts;

import java.time.Instant;
import java.util.UUID;

public record MarketSignalDetected(
        UUID eventId,
        String signalType,
        String summary,
        String geography,
        Instant detectedAt,
        String correlationId
) {
}
