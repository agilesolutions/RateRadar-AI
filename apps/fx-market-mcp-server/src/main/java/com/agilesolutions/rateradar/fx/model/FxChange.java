package com.agilesolutions.rateradar.fx.model;
import java.math.BigDecimal;
public record FxChange(FxObservation first, FxObservation last, BigDecimal changePercent) {}
