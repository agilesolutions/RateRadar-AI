package com.agilesolutions.rateradar.centralbank.model;
import java.time.LocalDate;
import java.math.BigDecimal;
public record Observation(String seriesId, LocalDate date, BigDecimal value, String unit, String source, boolean demo) {}
