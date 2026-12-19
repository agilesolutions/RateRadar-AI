package com.agilesolutions.rateradar.economic.tools;
import com.agilesolutions.rateradar.economic.provider.DemoProvider;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class EconomicToolsTest {
    private final EconomicTools tools = new EconomicTools(new DemoProvider());
    @Test void demoIsLabelledAndOrdered() {
        var rows = tools.history("ECB_POLICY_RATE", 2);
        assertEquals(2, rows.size()); assertTrue(rows.get(0).simulated());
        assertTrue(rows.get(0).period().compareTo(rows.get(1).period()) > 0);
    }
    @Test void rejectsInvalidInputs() {
        assertThrows(IllegalArgumentException.class, () -> tools.history("ECB_POLICY_RATE", 0));
        assertThrows(IllegalArgumentException.class, () -> tools.latest("UNKNOWN"));
    }
    @Test void comparisonUsesDecimalArithmetic() {
        assertEquals(new java.math.BigDecimal("-0.15"), tools.compare("ECB_POLICY_RATE").get("change"));
    }
}
