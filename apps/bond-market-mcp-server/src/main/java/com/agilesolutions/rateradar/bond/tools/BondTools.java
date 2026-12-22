package com.agilesolutions.rateradar.bond.tools;
import com.agilesolutions.rateradar.bond.model.*;
import com.agilesolutions.rateradar.bond.provider.*;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.context.McpAsyncRequestContext;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;
import java.time.*;
import java.util.*;
@Service
@RequiredArgsConstructor
public class BondTools {

    private final BondProvider provider;

    @Tool(description="List supported US Treasury par yield tenors and units.")
    public List<BondSeries> listBondSeries(McpSyncRequestContext ctx) {
        ctx.info("Listing supported US Treasury par yield tenors");
        return SeriesCatalog.list();
    }
    @Tool(description="Get latest available US Treasury par yield for a tenor within the last 14 calendar days. Percent, not decimal.")
    public Observation getLatestBondYield(@ToolParam(description="Tenor, e.g. 10Y") String series, McpSyncRequestContext ctx) {
        ctx.info("Retrieving latest bond yield for series: " + series);
        LocalDate today=LocalDate.now(ZoneOffset.UTC);
        var rows=provider.history(series,today.minusDays(14),today);
        if (rows.isEmpty()) throw new IllegalStateException("No observation in last 14 days");
        return rows.get(rows.size()-1);
    }
    @Tool(description="Get daily par yield history, inclusive ISO dates, maximum 366 days.")
    public List<Observation> getBondYieldHistory(@ToolParam(description="Tenor, e.g. 10Y") String series,
        @ToolParam(description="Start date YYYY-MM-DD") String from, @ToolParam(description="End date YYYY-MM-DD") String to, McpSyncRequestContext ctx) {
        LocalDate a=LocalDate.parse(from), b=LocalDate.parse(to); validate(a,b);
        ctx.info("Retrieving bond yield history for series: " + series + " from " + from + " to " + to);
        return provider.history(series,a,b);
    }
    @Tool(description="Calculate long tenor minus short tenor yield in basis points on latest common observation date within last 14 days; e.g. 10Y minus 2Y.")
    public Spread getYieldSpread(@ToolParam(description="Long tenor, e.g. 10Y") String longSeries,
        @ToolParam(description="Short tenor, e.g. 2Y") String shortSeries, McpSyncRequestContext ctx) {
        ctx.info("Calculating yield spread for series: " + longSeries + " and " + shortSeries);
        LocalDate end=LocalDate.now(ZoneOffset.UTC), start=end.minusDays(14);
        var a=provider.history(longSeries,start,end); var b=provider.history(shortSeries,start,end);
        Map<LocalDate,Observation> dates=new HashMap<>(); b.forEach(o -> dates.put(o.date(),o));
        for (int i=a.size()-1;i>=0;i--) {
            var x=a.get(i); var y=dates.get(x.date());
            if (y!=null) return new Spread(x.seriesId(),y.seriesId(),x.date(),x.yieldPercent().subtract(y.yieldPercent()).movePointRight(2),x.synthetic() || y.synthetic());
        }
        throw new IllegalStateException("No common observation date");
    }
    static void validate(LocalDate a, LocalDate b) {
        if (b.isBefore(a) || b.isAfter(a.plusDays(365))) throw new IllegalArgumentException("Range must be ordered and at most 366 calendar days inclusive");
        if (b.isAfter(LocalDate.now(ZoneOffset.UTC))) throw new IllegalArgumentException("End date cannot be in the future");
    }
}
