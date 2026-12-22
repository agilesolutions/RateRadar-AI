package com.agilesolutions.rateradar.bond.model;
import java.math.BigDecimal;
import java.time.LocalDate;
public record Observation(String seriesId, LocalDate date, BigDecimal yieldPercent, String source, boolean synthetic) {}
