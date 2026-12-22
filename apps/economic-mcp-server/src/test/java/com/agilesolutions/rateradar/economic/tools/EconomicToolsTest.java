package com.agilesolutions.rateradar.economic.tools;
import com.agilesolutions.rateradar.economic.provider.DemoProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class EconomicToolsTest {
    private final EconomicTools tools = new EconomicTools(new DemoProvider());

    @Mock
    private McpSyncRequestContext ctx;

    @Test void demoIsLabelledAndOrdered() {
        var rows = tools.history("ECB_POLICY_RATE", 2, ctx);
        assertEquals(2, rows.size()); assertTrue(rows.get(0).simulated());
        assertTrue(rows.get(0).period().compareTo(rows.get(1).period()) > 0);
    }
    @Test void rejectsInvalidInputs() {
        assertThrows(IllegalArgumentException.class, () -> tools.history("ECB_POLICY_RATE", 0, ctx));
        assertThrows(IllegalArgumentException.class, () -> tools.latest("UNKNOWN", ctx));
    }
    @Test void comparisonUsesDecimalArithmetic() {
        assertEquals(new java.math.BigDecimal("-0.15"), tools.compare("ECB_POLICY_RATE", ctx).get("change"));
    }
}
