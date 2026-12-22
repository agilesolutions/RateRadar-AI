package com.agilesolutions.rateradar.fx.provider;
import com.agilesolutions.rateradar.fx.model.FxObservation;
import tools.jackson.databind.json.JsonMapper;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.*;
import java.time.*;
import java.util.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
@Component
@ConditionalOnProperty(name="rateradar.provider",havingValue="frankfurter")
public class FrankfurterFxProvider implements FxProvider {
    private final HttpClient http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private final JsonMapper json=JsonMapper.builder().build();
    public List<FxObservation> history(String base,String quote,LocalDate from,LocalDate to) {
        String b=CurrencyPairs.base(base), q=CurrencyPairs.quote(quote);
        URI uri=URI.create("https://api.frankfurter.dev/v1/"+from+".."+to+"?base="+b+"&symbols="+q);
        try {
            var response=http.send(HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(25)).GET().build(),HttpResponse.BodyHandlers.ofString());
            if (response.statusCode()!=200) throw new IllegalStateException("Frankfurter HTTP "+response.statusCode());
            var root=json.readTree(response.body());
            if (!b.equals(root.path("base").asText()) || !root.path("rates").isObject()) throw new IllegalStateException("Unexpected FX response");
            var rows=new ArrayList<FxObservation>();
            for (var entry:root.path("rates").properties()) {
                LocalDate date=LocalDate.parse(entry.getKey()); var node=entry.getValue().path(q);
                if (!node.isNumber() || date.isBefore(from) || date.isAfter(to)) continue;
                BigDecimal rate=new BigDecimal(node.asText());
                if (rate.signum()>0) rows.add(new FxObservation(b,q,date,rate,false));
            }
            rows.sort(Comparator.comparing(FxObservation::date)); return rows;
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); throw new IllegalStateException("FX request interrupted",e); }
          catch (Exception e) { throw new IllegalStateException("FX provider failed",e); }
    }
}
