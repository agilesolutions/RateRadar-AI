package com.agilesolutions.rateradar.bond.provider;
import com.agilesolutions.rateradar.bond.model.Observation;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import java.net.*;
import java.net.http.*;
import java.time.*;
import java.util.*;
@Component
@ConditionalOnProperty(name="rateradar.provider", havingValue="treasury")
public class TreasuryProvider implements BondProvider {
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).followRedirects(HttpClient.Redirect.NORMAL).build();
    public List<Observation> history(String series, LocalDate from, LocalDate to) {
        String id=SeriesCatalog.normalize(series);
        var result=new ArrayList<Observation>();
        for (int year=from.getYear();year<=to.getYear();year++) {
            URI uri=URI.create("https://home.treasury.gov/resource-center/data-chart-center/interest-rates/pages/xml?data=daily_treasury_yield_curve&field_tdr_date_value="+year);
            var request=HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(30)).header("Accept","application/xml").GET().build();
            try {
                var response=client.send(request,HttpResponse.BodyHandlers.ofInputStream());
                try (var body=response.body()) {
                    if (response.statusCode()!=200) throw new IllegalStateException("Treasury HTTP " + response.statusCode());
                    result.addAll(TreasuryXml.parse(body,id,from,to));
                }
            } catch (InterruptedException e) { Thread.currentThread().interrupt(); throw new IllegalStateException("Treasury request interrupted",e); }
              catch (java.io.IOException e) { throw new IllegalStateException("Treasury request failed",e); }
        }
        result.sort(Comparator.comparing(Observation::date));
        return List.copyOf(result);
    }
}
