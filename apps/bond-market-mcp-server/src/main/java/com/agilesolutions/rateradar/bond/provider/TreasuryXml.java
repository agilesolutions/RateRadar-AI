package com.agilesolutions.rateradar.bond.provider;
import com.agilesolutions.rateradar.bond.model.Observation;
import org.w3c.dom.*;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
/** Parses Treasury Atom feeds. External entities and DTDs are forbidden. */
public final class TreasuryXml {
    private TreasuryXml() {}
    public static List<Observation> parse(InputStream input, String series, LocalDate from, LocalDate to) {
        String id = SeriesCatalog.normalize(series), field = SeriesCatalog.field(id);
        try {
            var f = DocumentBuilderFactory.newInstance(); f.setNamespaceAware(true);
            f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            f.setFeature("http://xml.org/sax/features/external-general-entities", false);
            f.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            f.setXIncludeAware(false); f.setExpandEntityReferences(false);
            Document doc = f.newDocumentBuilder().parse(input);
            NodeList entries = doc.getElementsByTagNameNS("*", "entry");
            var result = new ArrayList<Observation>();
            for (int i=0;i<entries.getLength();i++) {
                Element entry=(Element)entries.item(i);
                String date=text(entry,"NEW_DATE"), value=text(entry,field);
                if (date==null || value==null) continue;
                LocalDate day=LocalDate.parse(date.substring(0,10));
                if (!day.isBefore(from) && !day.isAfter(to))
                    result.add(new Observation(id,day,new BigDecimal(value),SeriesCatalog.SOURCE,false));
            }
            result.sort(Comparator.comparing(Observation::date));
            return List.copyOf(result);
        } catch (Exception e) { throw new IllegalStateException("Invalid Treasury XML feed",e); }
    }
    private static String text(Element entry,String name) {
        NodeList nodes=entry.getElementsByTagNameNS("*",name);
        if (nodes.getLength()==0) return null;
        String value=nodes.item(0).getTextContent().trim();
        return value.isEmpty() ? null : value;
    }
}
