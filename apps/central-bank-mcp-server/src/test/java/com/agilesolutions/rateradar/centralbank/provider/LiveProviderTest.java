package com.agilesolutions.rateradar.centralbank.provider;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
class LiveProviderTest {
    final LocalDate from=LocalDate.parse("2026-01-01"), to=LocalDate.parse("2026-01-31");
    @Test void fredSkipsMissingAndSorts() throws Exception {
        var s=SeriesCatalog.require("ECB_DEPOSIT");
        var rows=LiveProvider.parseFred(s,"observation_date,ECBDFR\n2026-01-03,2.50\n2026-01-01,.\n2026-01-02,2.25\n",from,to);
        assertEquals(2,rows.size()); assertEquals(new BigDecimal("2.25"),rows.get(0).value());
        assertFalse(rows.get(0).demo());
    }
    @Test void snbParsesOnlySelectedSeries() {
        var s=SeriesCatalog.require("SNB_POLICY");
        var rows=new LiveProvider().parseSnb(s,"""
          {"timeseries":[{"metadata":{"key":"EPB@SNB.snbgwdzid{LZ}"},
          "values":[{"date":"2026-01-02","value":-0.25}]}]}
          """,from,to);
        assertEquals(new BigDecimal("-0.25"),rows.get(0).value());
    }
    @Test void rejectsWrongSnbSeries() {
        assertThrows(IllegalStateException.class, () -> new LiveProvider().parseSnb(SeriesCatalog.require("SNB_POLICY"),
            "{\"timeseries\":[{\"metadata\":{\"key\":\"wrong\"}}]}",from,to));
    }
}
