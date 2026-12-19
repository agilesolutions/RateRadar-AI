package com.agilesolutions.rateradar.centralbank.provider;
import com.agilesolutions.rateradar.centralbank.model.*;
import java.time.*;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.io.*;
import java.util.*;
import org.apache.commons.csv.*;
import org.springframework.stereotype.Component;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.JsonNode;
/** Read-only allowlisted upstreams. No fallback to synthetic data on failure. */
@Component
@ConditionalOnProperty(name="rateradar.provider", havingValue="live")
public class LiveProvider implements RateProvider {
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10))
        .followRedirects(HttpClient.Redirect.NORMAL).build();
    private final ObjectMapper json = new ObjectMapper();
    public List<Observation> history(RateSeries s, LocalDate from, LocalDate to) {
        try {
            if (s.bank().equals("SNB")) {
                String url = "https://data.snb.ch/api/cube/snbgwdzid/data/json/en?dimSel=D0(LZ)&fromDate="+from+"&toDate="+to;
                return parseSnb(s, get(url), from, to);
            }
            String url = "https://fred.stlouisfed.org/graph/fredgraph.csv?id="+s.sourceId()+"&cosd="+from+"&coed="+to;
            return parseFred(s, get(url), from, to);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); throw new IllegalStateException("Upstream request interrupted", e);
        } catch (IOException e) { throw new IllegalStateException("Upstream request failed for "+s.id(), e); }
    }
    private String get(String url) throws IOException, InterruptedException {
        var req = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(25))
            .header("User-Agent", "RateRadar-CentralBank/0.1").GET().build();
        var response = http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode()!=200) throw new IOException("HTTP "+response.statusCode());
        return response.body();
    }
    static List<Observation> parseFred(RateSeries s, String body, LocalDate from, LocalDate to) throws IOException {
        List<Observation> result = new ArrayList<>();
        try (CSVParser csv = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).get().parse(new StringReader(body))) {
            for (CSVRecord row : csv) {
                String date = row.get(0), value = row.get(s.sourceId());
                if (value == null || value.isBlank() || value.equals(".")) continue;
                add(result,s,LocalDate.parse(date),new BigDecimal(value),from,to);
            }
        }
        result.sort(Comparator.comparing(Observation::date)); return List.copyOf(result);
    }
    List<Observation> parseSnb(RateSeries s, String body, LocalDate from, LocalDate to) {
        JsonNode root = json.readTree(body); List<Observation> result = new ArrayList<>();
        JsonNode series = root.path("timeseries");
        if (!series.isArray()) throw new IllegalStateException("Missing SNB timeseries");
        for (JsonNode ts : series) {
            // Selection is restricted to LZ; verify the returned key to avoid mixing series.
            String key = ts.path("metadata").path("key").asText("");
            if (!key.endsWith("{LZ}")) throw new IllegalStateException("Unexpected SNB series: "+key);
            for (JsonNode v : ts.path("values")) {
                if (!v.path("value").isNumber()) continue;
                add(result,s,LocalDate.parse(v.path("date").asText()),new BigDecimal(v.path("value").asText()),from,to);
            }
        }
        result.sort(Comparator.comparing(Observation::date)); return List.copyOf(result);
    }
    private static void add(List<Observation> out, RateSeries s, LocalDate d, BigDecimal v, LocalDate from, LocalDate to) {
        if (!d.isBefore(from) && !d.isAfter(to)) out.add(new Observation(s.id(),d,v,s.unit(),s.source(),false));
    }
}
