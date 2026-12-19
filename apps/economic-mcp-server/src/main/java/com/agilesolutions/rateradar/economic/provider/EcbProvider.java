package com.agilesolutions.rateradar.economic.provider;
import com.agilesolutions.rateradar.economic.model.*;
import org.apache.commons.csv.CSVFormat;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import java.net.URI;
import java.net.http.*;
import java.io.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
@Service
@ConditionalOnProperty(name="rateradar.provider", havingValue="ecb")
public class EcbProvider implements EconomicProvider {
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5))
            .followRedirects(HttpClient.Redirect.NEVER).build();
    public List<Observation> history(Indicator indicator, int limit) {
        String url = "https://data-api.ecb.europa.eu/service/data/" + indicator.key
                + "?lastNObservations=" + limit + "&format=csvdata";
        var request = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(20))
                .header("Accept", "text/csv").GET().build();
        try {
            var response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());
            if (response.statusCode() != 200) throw new IllegalStateException("ECB HTTP status " + response.statusCode());
            if (response.body().length > 1_000_000) throw new IllegalStateException("ECB response too large");
            return parse(indicator, new String(response.body(), java.nio.charset.StandardCharsets.UTF_8), url, limit);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); throw new IllegalStateException("ECB request interrupted", e);
        } catch (IOException e) { throw new IllegalStateException("ECB request failed", e); }
    }
    public static List<Observation> parse(Indicator indicator, String csv, String url, int limit) throws IOException {
        var result = new ArrayList<Observation>();
        var format = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).get();
        try (var parser = format.parse(new StringReader(csv))) {
            for (var row : parser) {
                if (!row.isMapped("TIME_PERIOD") || !row.isMapped("OBS_VALUE"))
                    throw new IllegalStateException("Unexpected ECB CSV schema");
                String value = row.get("OBS_VALUE");
                if (value == null || value.isBlank()) continue;
                result.add(new Observation(indicator.name(), row.get("TIME_PERIOD"), new BigDecimal(value),
                        indicator.unit, "ECB Data Portal", url, Instant.now(), false));
            }
        }
        result.sort(Comparator.comparing(Observation::period).reversed());
        return List.copyOf(result.subList(0, Math.min(limit, result.size())));
    }
}
