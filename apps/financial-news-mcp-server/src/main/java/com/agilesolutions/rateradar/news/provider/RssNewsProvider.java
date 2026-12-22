package com.agilesolutions.rateradar.news.provider;
import com.agilesolutions.rateradar.news.model.NewsItem;
import org.springframework.stereotype.Component;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.w3c.dom.*;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.*;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
@Component
@ConditionalOnProperty(name="rateradar.provider",havingValue="rss")
public class RssNewsProvider implements NewsProvider {
    private static final Map<String,String> FEEDS=Map.of("ECB","https://www.ecb.europa.eu/rss/press.html","FED","https://www.federalreserve.gov/feeds/press_all.xml");
    private final HttpClient client=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).followRedirects(HttpClient.Redirect.NEVER).build();
    public List<String> sources() { return List.of("ECB","FED"); }
    public List<NewsItem> latest(String source) {
        String url=FEEDS.get(source);
        if(url==null) throw new IllegalArgumentException("Unknown source: "+source);
        try {
            var req=HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(20)).header("User-Agent","RateRadar/0.1 RSS reader").GET().build();
            var response=client.send(req,HttpResponse.BodyHandlers.ofInputStream());
            try(InputStream in=response.body()) {
                if(response.statusCode()!=200) throw new IOException("Feed HTTP status "+response.statusCode());
                byte[] bytes=in.readNBytes(2_000_001);
                if(bytes.length>2_000_000) throw new IOException("Feed exceeds size limit");
                return parse(source,new ByteArrayInputStream(bytes));
            }
        } catch(InterruptedException e) { Thread.currentThread().interrupt(); throw new IllegalStateException("Feed request interrupted",e); }
          catch(Exception e) { throw new IllegalStateException("Cannot read "+source+" feed",e); }
    }
    static List<NewsItem> parse(String source,InputStream in) throws Exception {
        var f=DocumentBuilderFactory.newInstance();
        f.setFeature("http://apache.org/xml/features/disallow-doctype-decl",true);
        f.setFeature("http://xml.org/sax/features/external-general-entities",false);
        f.setFeature("http://xml.org/sax/features/external-parameter-entities",false);
        f.setXIncludeAware(false); f.setExpandEntityReferences(false);
        var doc=f.newDocumentBuilder().parse(in); var items=doc.getElementsByTagName("item");
        List<NewsItem> result=new ArrayList<>();
        for(int i=0;i<Math.min(items.getLength(),100);i++) {
            Element e=(Element)items.item(i); String title=field(e,"title"), link=field(e,"link"), summary=field(e,"description");
            if(title.isBlank()) continue;
            String id=field(e,"guid"); if(id.isBlank()) id=link; if(id.isBlank()) id=title;
            result.add(new NewsItem(source+":"+id,source,title,summary,link,date(field(e,"pubDate")),NewsClassifier.sentiment(title+" "+summary),false));
        }
        result.sort(Comparator.comparing(NewsItem::publishedAt,Comparator.nullsLast(Comparator.reverseOrder())));
        return List.copyOf(result);
    }
    private static String field(Element e,String name) { var n=e.getElementsByTagName(name); return n.getLength()==0?"":n.item(0).getTextContent().trim(); }
    private static Instant date(String s) { try { return ZonedDateTime.parse(s,DateTimeFormatter.RFC_1123_DATE_TIME).toInstant(); } catch(Exception e) { return null; } }
}
