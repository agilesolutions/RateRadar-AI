package com.agilesolutions.rateradar.fx.provider;
import com.agilesolutions.rateradar.fx.model.FxObservation;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
@Component
@ConditionalOnProperty(name="rateradar.provider",havingValue="demo",matchIfMissing=true)
public class DemoFxProvider implements FxProvider {
    private static final Map<String,Double> BASE=Map.of("USD",1.08,"CHF",0.94,"GBP",0.85,"JPY",161.0,"CAD",1.47,"AUD",1.65,"NOK",11.4,"SEK",11.2);
    public List<FxObservation> history(String base,String quote,LocalDate from,LocalDate to) {
        base=CurrencyPairs.base(base); quote=CurrencyPairs.quote(quote);
        var rows=new ArrayList<FxObservation>();
        for (LocalDate d=from; !d.isAfter(to); d=d.plusDays(1)) {
            if (d.getDayOfWeek().getValue()>5) continue;
            double value=BASE.get(quote)*(1+0.015*Math.sin(d.toEpochDay()/19.0));
            rows.add(new FxObservation(base,quote,d,BigDecimal.valueOf(value).setScale(6,java.math.RoundingMode.HALF_UP),true));
        }
        return rows;
    }
}
