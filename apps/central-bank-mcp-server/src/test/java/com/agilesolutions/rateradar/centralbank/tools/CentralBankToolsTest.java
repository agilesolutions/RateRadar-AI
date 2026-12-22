package com.agilesolutions.rateradar.centralbank.tools;

import com.agilesolutions.rateradar.centralbank.provider.DemoProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CentralBankToolsTest {
    final CentralBankTools tools=new CentralBankTools(new DemoProvider());

    @Mock
    private McpSyncRequestContext ctx;

    @Test void listsSixSeries() { assertEquals(6,tools.listCentralBankRates(ctx).size()); }
    @Test void comparesInBasisPoints() {
        var change=tools.compareRateDates("ECB_DEPOSIT","2026-01-01","2026-02-01",ctx);
        assertEquals(0,new BigDecimal("5").compareTo(change.basisPoints()));
        assertTrue(change.earlier().demo());
    }
    @Test void rejectsInvalidInputs() {
        assertThrows(IllegalArgumentException.class,()->tools.getRateHistory("unknown","2026-01-01","2026-02-01",ctx));
        assertThrows(IllegalArgumentException.class,()->tools.getRateHistory("ECB_DEPOSIT","2026-02-01","2026-01-01",ctx));
    }
}
