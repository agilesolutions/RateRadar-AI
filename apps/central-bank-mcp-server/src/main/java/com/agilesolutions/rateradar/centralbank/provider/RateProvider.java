package com.agilesolutions.rateradar.centralbank.provider;
import com.agilesolutions.rateradar.centralbank.model.*;
import java.time.LocalDate;
import java.util.List;
public interface RateProvider {
    List<Observation> history(RateSeries series, LocalDate from, LocalDate to);
}
