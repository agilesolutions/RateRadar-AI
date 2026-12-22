package com.agilesolutions.rateradar.centralbank.tools;
import com.agilesolutions.rateradar.centralbank.model.*;
import com.agilesolutions.rateradar.centralbank.provider.*;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;
@Service
@RequiredArgsConstructor
public class CentralBankTools {
    private final RateProvider provider;

    @Tool(description="List supported central bank rate series, identifiers, units and source links.")
    public List<RateSeries> listCentralBankRates(McpSyncRequestContext ctx) {
        ctx.info("Listing supported central bank rate series");
        return SeriesCatalog.ALL; }

    @Tool(description="Get the latest available observation within the past 365 days for one rate series. Returns an error if no data exists.")
    public Observation getLatestRate(@ToolParam(description="Series ID, e.g. SNB_POLICY") String seriesId, McpSyncRequestContext ctx) {
        LocalDate today=LocalDate.now(ZoneOffset.UTC);
        List<Observation> data=history(seriesId,today.minusDays(365),today);
        ctx.info("Retrieving latest rate for series: " + seriesId);
        return data.get(data.size()-1);
    }
    @Tool(description="Get chronological rate observations within inclusive ISO dates, maximum 10 years.")
    public List<Observation> getRateHistory(@ToolParam(description="Series ID") String seriesId,
            @ToolParam(description="Start date YYYY-MM-DD") String from,
            @ToolParam(description="End date YYYY-MM-DD") String to,
                                            McpSyncRequestContext ctx) {
        ctx.info("Retrieving rate history for series: " + seriesId + " from " + from + " to " + to);
        return history(seriesId,LocalDate.parse(from),LocalDate.parse(to));
    }
    @Tool(description="Compare the latest observations on or before two dates, using a 365-day lookback per date. Difference is later minus earlier in basis points.")
    public RateChange compareRateDates(@ToolParam(description="Series ID") String seriesId,
            @ToolParam(description="Earlier date YYYY-MM-DD") String earlier,
            @ToolParam(description="Later date YYYY-MM-DD") String later,
            McpSyncRequestContext ctx) {
        LocalDate a=LocalDate.parse(earlier), b=LocalDate.parse(later);
        if (a.isAfter(b)) throw new IllegalArgumentException("earlier must be <= later");
        Observation x=asOf(seriesId,a), y=asOf(seriesId,b);
        ctx.info("Comparing rates for series: " + seriesId);
        return new RateChange(x,y,y.value().subtract(x.value()).multiply(BigDecimal.valueOf(100)));
    }
    private Observation asOf(String id, LocalDate d) {
        List<Observation> data=history(id,d.minusDays(365),d); return data.get(data.size()-1);
    }
    private List<Observation> history(String id, LocalDate from, LocalDate to) {
        if (from.isAfter(to) || from.plusYears(10).isBefore(to)) throw new IllegalArgumentException("Invalid range (maximum 10 years)");
        var result=provider.history(SeriesCatalog.require(id),from,to).stream().sorted(Comparator.comparing(Observation::date)).toList();
        if (result.isEmpty()) throw new IllegalStateException("No observations in requested range");
        return result;
    }
}
