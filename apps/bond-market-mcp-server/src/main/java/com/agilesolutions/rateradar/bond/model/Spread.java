package com.agilesolutions.rateradar.bond.model;
import java.math.BigDecimal;
import java.time.LocalDate;
public record Spread(String longSeries, String shortSeries, LocalDate date, BigDecimal basisPoints, boolean synthetic) {}
