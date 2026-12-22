package com.agilesolutions.rateradar.news.provider;
import com.agilesolutions.rateradar.news.model.NewsItem;
import java.util.List;
public interface NewsProvider {
    List<String> sources();
    List<NewsItem> latest(String source);
}
