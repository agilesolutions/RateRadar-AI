package com.agilesolutions.rateradar.bond.provider;
import com.agilesolutions.rateradar.bond.model.Observation;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
@Component
@ConditionalOnProperty(name="rateradar.provider", havingValue="demo", matchIfMissing=true)
public class DemoProvider implements BondProvider {
    public List<Observation> history(String series, LocalDate from, LocalDate to) {
        String id = SeriesCatalog.normalize(series);
        int index = SeriesCatalog.list().stream().map(s -> s.id()).toList().indexOf(id);
        var result = new ArrayList<Observation>();
        for (LocalDate d=from; !d.isAfter(to); d=d.plusDays(1)) {
            if (d.getDayOfWeek().getValue()>5) continue;
            var value = BigDecimal.valueOf(350L + index*4L + Math.floorMod(d.toEpochDay(), 23), 2);
            result.add(new Observation(id,d,value,"synthetic demo",true));
        }
        return List.copyOf(result);
    }
}
