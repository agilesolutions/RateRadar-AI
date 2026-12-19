package com.agilesolutions.rateradar.centralbank.model;
import java.math.BigDecimal;
public record RateChange(Observation earlier, Observation later, BigDecimal basisPoints) {}
