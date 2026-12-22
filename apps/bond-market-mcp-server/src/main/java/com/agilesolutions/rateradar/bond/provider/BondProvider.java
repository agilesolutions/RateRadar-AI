package com.agilesolutions.rateradar.bond.provider;
import com.agilesolutions.rateradar.bond.model.Observation;
import java.time.LocalDate;
import java.util.List;
public interface BondProvider {
    List<Observation> history(String series, LocalDate from, LocalDate to);
}
