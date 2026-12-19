package com.agilesolutions.rateradar.centralbank.tools;
import com.agilesolutions.rateradar.centralbank.provider.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
class CentralBankToolsTest {
    final CentralBankTools tools=new CentralBankTools(new DemoProvider());
    @Test void listsSixSeries() { assertEquals(6,tools.listCentralBankRates().size()); }
    @Test void comparesInBasisPoints() {
        var change=tools.compareRateDates("ECB_DEPOSIT","2026-01-01","2026-02-01");
        assertEquals(0,new BigDecimal("5").compareTo(change.basisPoints()));
        assertTrue(change.earlier().demo());
    }
    @Test void rejectsInvalidInputs() {
        assertThrows(IllegalArgumentException.class,()->tools.getRateHistory("unknown","2026-01-01","2026-02-01"));
        assertThrows(IllegalArgumentException.class,()->tools.getRateHistory("ECB_DEPOSIT","2026-02-01","2026-01-01"));
    }
}
