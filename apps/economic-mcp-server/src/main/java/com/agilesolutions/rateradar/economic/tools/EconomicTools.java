package com.agilesolutions.rateradar.economic.tools;

import com.agilesolutions.rateradar.economic.model.Indicator;
import com.agilesolutions.rateradar.economic.model.Observation;
import com.agilesolutions.rateradar.economic.provider.EconomicProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class EconomicTools {
    private final EconomicProvider provider;

    @McpTool(name="list_economic_indicators", description="List supported economic indicators and units.")
    public List<Map<String,String>> listIndicators(McpSyncRequestContext ctx) {
        ctx.info("Listing supported economic indicators");
        return Arrays.stream(Indicator.values()).map(i -> Map.of("id", i.name(),
                "description", i.description, "unit", i.unit)).toList();
    }
    @McpTool(name="get_latest_observation", description="Latest available observation with source metadata. Demo mode is synthetic.")
    public Observation latest(@McpToolParam(description="Indicator ID", required=true) String indicator, McpSyncRequestContext ctx) {
        var rows = provider.history(parse(indicator), 1);
        if (rows.isEmpty()) throw new IllegalStateException("No observation available");
        ctx.info("Retrieving latest observation for indicator: " + indicator);
        return rows.getFirst();
    }
    @McpTool(name="get_indicator_history", description="Recent observations newest first; limit 1 to 24.")
    public List<Observation> history(@McpToolParam(description="Indicator ID", required=true) String indicator,
            @McpToolParam(description="Number of observations, 1 to 24", required=true) int limit, McpSyncRequestContext ctx) {
        if (limit < 1 || limit > 24) throw new IllegalArgumentException("limit must be 1..24");
        return provider.history(parse(indicator), limit);
    }
    @McpTool(name="compare_indicator_periods", description="Latest two observations and arithmetic change in indicator units.")
    public Map<String,Object> compare(@McpToolParam(description="Indicator ID", required=true) String indicator, McpSyncRequestContext ctx) {
        var rows = provider.history(parse(indicator), 2);
        if (rows.size() < 2) throw new IllegalStateException("Two observations required");
        var latest = rows.get(0); var previous = rows.get(1);
        ctx.info("Comparing observations for indicator: " + indicator);
        return Map.of("latest", latest, "previous", previous, "change", latest.value().subtract(previous.value()), "unit", latest.unit());
    }
    private static Indicator parse(String value) {
        if (value == null) throw new IllegalArgumentException("Indicator is required");
        try { return Indicator.valueOf(value.trim().toUpperCase(Locale.ROOT)); }
        catch (IllegalArgumentException e) { throw new IllegalArgumentException("Unsupported indicator; use list_economic_indicators"); }
    }
}
