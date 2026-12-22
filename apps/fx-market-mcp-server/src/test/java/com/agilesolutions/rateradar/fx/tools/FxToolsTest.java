package com.agilesolutions.rateradar.fx.tools;
import com.agilesolutions.rateradar.fx.provider.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;

import java.time.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class FxToolsTest {
    final FxTools tools=new FxTools(new DemoFxProvider());

    @Mock
    private McpSyncRequestContext ctx;

    @Test
    void latestIsSynthetic() { var r=tools.getLatestFxRate("chf", ctx); assertEquals("CHF",r.quote()); assertTrue(r.synthetic()); assertTrue(r.rate().signum()>0); }

    @Test
    void rejectsUnsupported() { assertThrows(IllegalArgumentException.class,()->tools.getLatestFxRate("XYZ", ctx)); }

    @Test
    void rejectsInvalidRange() { assertThrows(IllegalArgumentException.class,()->tools.getFxRateHistory("USD","2024-02-01","2024-01-01", ctx)); }

    @Test
    void comparesActualObservationDates() { var c=tools.compareFxRates("USD","2024-01-01","2024-01-10", ctx); assertTrue(c.first().date().isBefore(c.last().date())); assertNotNull(c.changePercent()); }
}
