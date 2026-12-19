package com.agilesolutions.rateradar.economic.provider;
import com.agilesolutions.rateradar.economic.model.Indicator;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class EcbProviderTest {
    @Test void parsesAndSortsCsv() throws Exception {
        String csv = "TIME_PERIOD,OBS_VALUE\n2025-01,2.1\n2025-02,2.3\n";
        var rows = EcbProvider.parse(Indicator.EURO_AREA_INFLATION, csv, "test", 1);
        assertEquals("2025-02", rows.get(0).period()); assertFalse(rows.get(0).simulated());
    }
}
