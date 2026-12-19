package com.agilesolutions.rateradar.economic.provider;
import com.agilesolutions.rateradar.economic.model.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
@Service
@ConditionalOnProperty(name="rateradar.provider", havingValue="demo", matchIfMissing=true)
public class DemoProvider implements EconomicProvider {
    public List<Observation> history(Indicator indicator, int limit) {
        String[] values = switch (indicator) {
            case ECB_POLICY_RATE -> new String[]{"2.00", "2.15", "2.40"};
            case EURO_AREA_INFLATION -> new String[]{"2.1", "2.3", "2.6"};
            case EUR_USD -> new String[]{"1.08", "1.07", "1.06"};
            case EUR_CHF -> new String[]{"0.94", "0.95", "0.96"};
        };
        var result = new ArrayList<Observation>();
        Instant now = Instant.now();
        for (int i=0; i<Math.min(limit, values.length); i++) {
            LocalDate date = LocalDate.of(2025, 3, 1).minusMonths(i);
            String period = indicator == Indicator.EURO_AREA_INFLATION ? YearMonth.from(date).toString() : date.toString();
            result.add(new Observation(indicator.name(), period, new BigDecimal(values[i]), indicator.unit,
                    "SYNTHETIC DEMO", "", now, true));
        }
        return List.copyOf(result);
    }
}
