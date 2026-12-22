package com.agilesolutions.rateradar.news.provider;
import java.util.Locale;
public final class NewsClassifier {
    private NewsClassifier() {}
    public static String sentiment(String text) {
        String s=text.toLowerCase(Locale.ROOT);
        boolean positive=contains(s,"growth","recovery","easing","optimism");
        boolean negative=contains(s,"recession","crisis","inflation","downturn","tightening");
        return positive==negative ? "NEUTRAL_OR_MIXED" : positive ? "POSITIVE" : "NEGATIVE";
    }
    public static String category(String text) {
        String s=text.toLowerCase(Locale.ROOT);
        if (contains(s,"interest rate","monetary policy","rate decision","policy rate")) return "MONETARY_POLICY";
        if (contains(s,"inflation","consumer price","cpi")) return "INFLATION";
        if (contains(s,"bond","yield","treasury")) return "BONDS";
        if (contains(s,"currency","exchange rate","foreign exchange")) return "FX";
        if (contains(s,"recession","growth","gdp","employment")) return "MACRO";
        return "OTHER";
    }
    private static boolean contains(String s,String... words) { for (String w:words) if(s.contains(w)) return true; return false; }
}
