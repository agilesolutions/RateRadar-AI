package com.agilesolutions.rateradar.fx.provider;
import java.util.List;
import java.util.Locale;
public final class CurrencyPairs {
    private CurrencyPairs() {}
    public static final List<String> QUOTES = List.of("USD","CHF","GBP","JPY","CAD","AUD","NOK","SEK");
    public static String base(String s) {
        if (s==null || !s.trim().equalsIgnoreCase("EUR")) throw new IllegalArgumentException("Base must be EUR");
        return "EUR";
    }
    public static String quote(String s) {
        String q=s==null?"":s.trim().toUpperCase(Locale.ROOT);
        if (!QUOTES.contains(q)) throw new IllegalArgumentException("Unsupported quote: "+q);
        return q;
    }
}
