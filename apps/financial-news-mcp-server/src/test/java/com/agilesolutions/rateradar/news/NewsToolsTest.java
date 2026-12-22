package com.agilesolutions.rateradar.news;
import com.agilesolutions.rateradar.news.provider.*;
import com.agilesolutions.rateradar.news.tools.NewsTools;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NewsToolsTest {
    final NewsTools tools=new NewsTools(new DemoNewsProvider());

    @Mock
    private McpSyncRequestContext ctx;

    @Test void demoSourcesAndSearch() {
        assertEquals(2,tools.listNewsSources(ctx).size());
        assertTrue(tools.getLatestNews("ECB",1, ctx).get(0).synthetic());
        assertEquals(1,tools.searchFinancialNews("ECB","inflation",5, ctx).size());
        assertEquals(1,tools.detectNewsSignals("ECB",5, ctx).size());
    }
    @Test void invalidInput() {
        assertThrows(IllegalArgumentException.class,()->tools.getLatestNews("ECB",0, ctx));
        assertThrows(IllegalArgumentException.class,()->tools.getLatestNews("BAD",1, ctx));
        assertThrows(IllegalArgumentException.class,()->tools.searchFinancialNews("ECB"," ",1, ctx));
    }
    @Test void classification() {
        assertEquals("MONETARY_POLICY",NewsClassifier.category("Interest rate decision"));
        assertEquals("NEGATIVE",NewsClassifier.sentiment("recession"));
        assertEquals("NEUTRAL_OR_MIXED",NewsClassifier.sentiment("growth and recession"));
    }
}
