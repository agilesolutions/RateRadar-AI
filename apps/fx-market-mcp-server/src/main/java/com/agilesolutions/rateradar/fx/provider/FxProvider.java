package com.agilesolutions.rateradar.fx.provider;
import java.time.LocalDate;
import java.util.List;
import com.agilesolutions.rateradar.fx.model.FxObservation;
public interface FxProvider {
    List<FxObservation> history(String base, String quote, LocalDate from, LocalDate to);
}
