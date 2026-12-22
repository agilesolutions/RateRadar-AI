package com.agilesolutions.rateradar.bond;
import com.agilesolutions.rateradar.bond.provider.*;
import com.agilesolutions.rateradar.bond.tools.BondTools;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class BondToolsTest {

    @Mock
    private McpSyncRequestContext ctx;

    @Test void demoAndSpread() {
        var tools=new BondTools(new DemoProvider());
        assertEquals(13,tools.listBondSeries(ctx).size());
        assertTrue(tools.getLatestBondYield("10Y", ctx).synthetic());
        assertTrue(tools.getYieldSpread("10Y","2Y", ctx).synthetic());
        assertThrows(IllegalArgumentException.class, () -> tools.getLatestBondYield("bad", ctx));
        assertThrows(IllegalArgumentException.class, () -> tools.getBondYieldHistory("10Y","2020-01-02","2020-01-01", ctx));
    }
    @Test void parsesTreasuryAtom() {
        String xml="<feed xmlns='http://www.w3.org/2005/Atom' xmlns:d='urn:data'><entry><d:NEW_DATE>2025-01-02T00:00:00</d:NEW_DATE><d:BC_10YEAR>4.57</d:BC_10YEAR></entry></feed>";
        var rows=TreasuryXml.parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)),"10Y",LocalDate.parse("2025-01-01"),LocalDate.parse("2025-01-03"));
        assertEquals("4.57",rows.get(0).yieldPercent().toPlainString());
        assertFalse(rows.get(0).synthetic());
    }
}
