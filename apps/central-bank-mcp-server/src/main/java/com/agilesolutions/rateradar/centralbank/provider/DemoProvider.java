package com.agilesolutions.rateradar.centralbank.provider;
import com.agilesolutions.rateradar.centralbank.model.*;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
@Component
@ConditionalOnProperty(name="rateradar.provider", havingValue="demo", matchIfMissing=true)
public class DemoProvider implements RateProvider {
    public List<Observation> history(RateSeries s, LocalDate from, LocalDate to) {
        int base = switch(s.bank()) { case "ECB" -> 250; case "FED" -> 425; default -> 25; };
        return java.util.stream.IntStream.range(0, 12).mapToObj(i -> {
            LocalDate d = LocalDate.of(2026, 1, 1).plusMonths(i);
            return new Observation(s.id(), d, BigDecimal.valueOf(base + i * 5, 2), "percent", "synthetic demo", true);
        }).filter(o -> !o.date().isBefore(from) && !o.date().isAfter(to)).toList();
    }
}
