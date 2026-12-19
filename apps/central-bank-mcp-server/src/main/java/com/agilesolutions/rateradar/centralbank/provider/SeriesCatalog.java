package com.agilesolutions.rateradar.centralbank.provider;
import com.agilesolutions.rateradar.centralbank.model.RateSeries;
import java.util.List;
public final class SeriesCatalog {
    private SeriesCatalog() {}
    public static final List<RateSeries> ALL = List.of(
        new RateSeries("ECB_DEPOSIT", "ECB", "Deposit facility rate", "percent", "https://fred.stlouisfed.org/series/ECBDFR", "ECBDFR"),
        new RateSeries("ECB_REFINANCING", "ECB", "Main refinancing operations rate", "percent", "https://fred.stlouisfed.org/series/ECBMRRFR", "ECBMRRFR"),
        new RateSeries("FED_EFFECTIVE", "FED", "Effective federal funds rate (not target range)", "percent", "https://fred.stlouisfed.org/series/DFF", "DFF"),
        new RateSeries("FED_UPPER", "FED", "Federal funds target upper limit", "percent", "https://fred.stlouisfed.org/series/DFEDTARU", "DFEDTARU"),
        new RateSeries("FED_LOWER", "FED", "Federal funds target lower limit", "percent", "https://fred.stlouisfed.org/series/DFEDTARL", "DFEDTARL"),
        new RateSeries("SNB_POLICY", "SNB", "Swiss National Bank policy rate", "percent", "https://data.snb.ch/en/topics/ziredev/cube/snbgwdzid", "LZ")
    );
    public static RateSeries require(String id) {
        return ALL.stream().filter(s -> s.id().equalsIgnoreCase(id)).findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Unknown series: " + id));
    }
}
