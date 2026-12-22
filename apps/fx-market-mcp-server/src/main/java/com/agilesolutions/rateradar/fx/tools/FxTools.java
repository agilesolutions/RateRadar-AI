package com.agilesolutions.rateradar.fx.tools;
import com.agilesolutions.rateradar.fx.model.*;
import com.agilesolutions.rateradar.fx.provider.*;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;
import java.math.*;
import java.time.*;
import java.util.*;
@Service
@RequiredArgsConstructor
public class FxTools {

    private final FxProvider provider;

    @Tool(description="List supported EUR base currency quotes. Rates are quote currency units per one EUR.")
    public Map<String,Object> listFxPairs(McpSyncRequestContext ctx) {
        ctx.info("Listing supported EUR base currency quotes");
        return Map.of("base","EUR","quotes",CurrencyPairs.QUOTES);
    }
    @Tool(description="Get latest available EUR reference rate in last 14 calendar days; not a tradable quote.")
    public FxObservation getLatestFxRate(@ToolParam(description="Quote currency, e.g. CHF or USD") String quote, McpSyncRequestContext ctx) {
        LocalDate end=LocalDate.now(ZoneOffset.UTC);
        var rows=provider.history("EUR",quote,end.minusDays(14),end);
        if (rows.isEmpty()) throw new IllegalStateException("No recent FX observation");
        ctx.info("Retrieving latest EUR reference rate for " + quote);
        return rows.get(rows.size()-1);
    }
    @Tool(description="Get daily EUR reference rates for inclusive ISO dates, maximum 366 calendar days. Missing weekends and holidays are not filled.")
    public List<FxObservation> getFxRateHistory(@ToolParam(description="Quote currency, e.g. CHF") String quote,
        @ToolParam(description="Start date YYYY-MM-DD") String from, @ToolParam(description="End date YYYY-MM-DD") String to, McpSyncRequestContext ctx) {
        LocalDate a=LocalDate.parse(from), b=LocalDate.parse(to); validate(a,b);
        ctx.info("Retrieving EUR reference rates for " + quote + " from " + from + " to " + to);
        return provider.history("EUR",quote,a,b);
    }
    @Tool(description="Compare first and last available EUR reference rates within inclusive dates. Percent change = (last/first - 1) * 100.")
    public FxChange compareFxRates(@ToolParam(description="Quote currency") String quote,
        @ToolParam(description="Start date YYYY-MM-DD") String from, @ToolParam(description="End date YYYY-MM-DD") String to, McpSyncRequestContext ctx) {
        var rows=getFxRateHistory(quote,from,to, ctx);
        if (rows.size()<2) throw new IllegalStateException("At least two observations required");
        var first=rows.get(0); var last=rows.get(rows.size()-1);
        var change=last.rate().divide(first.rate(),MathContext.DECIMAL128).subtract(BigDecimal.ONE).movePointRight(2).setScale(4,RoundingMode.HALF_UP);
        ctx.info("Comparing EUR reference rates for " + quote);
        return new FxChange(first,last,change);
    }
    static void validate(LocalDate a,LocalDate b) {
        if (b.isBefore(a) || b.isAfter(a.plusDays(365))) throw new IllegalArgumentException("Range must be ordered and at most 366 calendar days inclusive");
        if (b.isAfter(LocalDate.now(ZoneOffset.UTC))) throw new IllegalArgumentException("End date cannot be in the future");
    }
}
