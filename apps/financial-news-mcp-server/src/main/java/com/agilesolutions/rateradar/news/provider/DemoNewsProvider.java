package com.agilesolutions.rateradar.news.provider;
import com.agilesolutions.rateradar.news.model.NewsItem;
import org.springframework.stereotype.Component;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import java.time.Instant;
import java.util.List;
@Component
@ConditionalOnProperty(name="rateradar.provider",havingValue="demo",matchIfMissing=true)
public class DemoNewsProvider implements NewsProvider {
    public List<String> sources() { return List.of("ECB","FED"); }
    public List<NewsItem> latest(String source) {
        if (!sources().contains(source)) throw new IllegalArgumentException("Unknown source: " + source);
        String title=source.equals("ECB") ? "Demo: inflation and interest rate outlook" : "Demo: growth and monetary policy outlook";
        return List.of(new NewsItem("demo-"+source,source,title,"Synthetic example, not a real announcement.","",Instant.parse("2026-01-01T12:00:00Z"),NewsClassifier.sentiment(title),true));
    }
}
