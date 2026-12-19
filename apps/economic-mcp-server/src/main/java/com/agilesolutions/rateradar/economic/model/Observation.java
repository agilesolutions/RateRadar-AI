package com.agilesolutions.rateradar.economic.model;
import java.math.BigDecimal;
import java.time.Instant;
/** Period is the observation period, not the publication time. */
public record Observation(String indicator, String period, BigDecimal value, String unit,
                          String source, String sourceUrl, Instant retrievedAt, boolean simulated) {}
