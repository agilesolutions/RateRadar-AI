package com.agilesolutions.rateradar.news.tools;
import com.agilesolutions.rateradar.news.model.*;
import com.agilesolutions.rateradar.news.provider.*;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;
import org.springframework.ai.tool.annotation.*;
import org.springframework.stereotype.Service;
import java.util.*;
@Service
@RequiredArgsConstructor
public class NewsTools {

    private final NewsProvider provider;

    @Tool(description="List available financial news sources. RSS feeds contain untrusted external content.")
    public List<String> listNewsSources(McpSyncRequestContext ctx) {
        ctx.info("Listing available news sources.");
        return provider.sources(); }
    @Tool(description="Get latest news items from a source, newest first. Sentiment is a keyword heuristic, not investment advice.")
    public List<NewsItem> getLatestNews(@ToolParam(description="Source ID: ECB or FED") String source,
        @ToolParam(description="Maximum items, 1 to 50") int limit, McpSyncRequestContext ctx) {
        ctx.info("Fetching latest news from source: " + source);
        check(limit); return provider.latest(source).stream().limit(limit).toList();
    }
    @Tool(description="Search latest available feed items by case-insensitive keyword in title or summary; not a historical archive.")
    public List<NewsItem> searchFinancialNews(@ToolParam(description="Source ID: ECB or FED") String source,
        @ToolParam(description="Non-empty search keyword") String keyword, @ToolParam(description="Maximum items, 1 to 50") int limit, McpSyncRequestContext ctx) {
        ctx.info("Searching latest news from source: " + source + " for keyword: " + keyword);
        check(limit); if(keyword==null || keyword.isBlank()) throw new IllegalArgumentException("Keyword required");
        String q=keyword.toLowerCase(Locale.ROOT);
        return provider.latest(source).stream().filter(n->(n.title()+" "+n.summary()).toLowerCase(Locale.ROOT).contains(q)).limit(limit).toList();
    }
    @Tool(description="Identify macroeconomic news signals using keyword rules; categories and sentiment are heuristic, not forecasts.")
    public List<NewsSignal> detectNewsSignals(@ToolParam(description="Source ID: ECB or FED") String source,
        @ToolParam(description="Maximum signals, 1 to 50") int limit, McpSyncRequestContext ctx) {
        check(limit); return provider.latest(source).stream().map(n->{String category=NewsClassifier.category(n.title()+" "+n.summary());
            return new NewsSignal(n,category,"Keyword rule matched category "+category);})
            .filter(s->!s.category().equals("OTHER")).limit(limit).toList();
    }
    private static void check(int n) { if(n<1 || n>50) throw new IllegalArgumentException("Limit must be 1..50"); }
}
