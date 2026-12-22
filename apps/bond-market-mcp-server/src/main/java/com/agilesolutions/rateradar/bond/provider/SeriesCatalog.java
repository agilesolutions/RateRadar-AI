package com.agilesolutions.rateradar.bond.provider;
import com.agilesolutions.rateradar.bond.model.BondSeries;
import java.util.*;
public final class SeriesCatalog {
    private SeriesCatalog() {}
    public static final String SOURCE = "US Treasury daily par yield curve";
    private static final Map<String,String> TENORS;
    static {
        var m = new LinkedHashMap<String,String>();
        m.put("1M","BC_1MONTH"); m.put("2M","BC_2MONTH"); m.put("3M","BC_3MONTH");
        m.put("4M","BC_4MONTH"); m.put("6M","BC_6MONTH"); m.put("1Y","BC_1YEAR");
        m.put("2Y","BC_2YEAR"); m.put("3Y","BC_3YEAR"); m.put("5Y","BC_5YEAR");
        m.put("7Y","BC_7YEAR"); m.put("10Y","BC_10YEAR"); m.put("20Y","BC_20YEAR"); m.put("30Y","BC_30YEAR");
        TENORS = Collections.unmodifiableMap(m);
    }
    public static String field(String id) {
        String key = id == null ? "" : id.trim().toUpperCase(Locale.ROOT);
        if (!TENORS.containsKey(key)) throw new IllegalArgumentException("Unknown tenor: " + id);
        return TENORS.get(key);
    }
    public static String normalize(String id) { field(id); return id.trim().toUpperCase(Locale.ROOT); }
    public static List<BondSeries> list() {
        return TENORS.keySet().stream().map(k -> new BondSeries(k,"US Treasury " + k + " par yield",k,"percent",SOURCE)).toList();
    }
}
