package com.agilesolutions.rateradar.fx.model;
import java.math.BigDecimal;
import java.time.LocalDate;
public record FxObservation(String base, String quote, LocalDate date, BigDecimal rate, boolean synthetic) {}
