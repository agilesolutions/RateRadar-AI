package com.agilesolutions.rateradar.economic.provider;
import com.agilesolutions.rateradar.economic.model.*;
import java.util.List;
public interface EconomicProvider { List<Observation> history(Indicator indicator, int limit); }
