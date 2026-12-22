package com.agilesolutions.rateradar.news.model;
import java.time.Instant;
public record NewsItem(String id, String source, String title, String summary, String url,
                       Instant publishedAt, String sentiment, boolean synthetic) {}
