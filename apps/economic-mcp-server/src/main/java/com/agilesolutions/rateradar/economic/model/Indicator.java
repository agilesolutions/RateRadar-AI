package com.agilesolutions.rateradar.economic.model;
public enum Indicator {
    ECB_POLICY_RATE("FM/B.U2.EUR.4F.KR.MRR_FR.LEV", "percent", "ECB main refinancing operations rate"),
    EURO_AREA_INFLATION("ICP/M.U2.N.000000.4.ANR", "percent year-on-year", "Euro area HICP annual rate"),
    EUR_USD("EXR/D.USD.EUR.SP00.A", "USD per EUR", "ECB USD reference exchange rate"),
    EUR_CHF("EXR/D.CHF.EUR.SP00.A", "CHF per EUR", "ECB CHF reference exchange rate");
    public final String key, unit, description;
    Indicator(String key, String unit, String description) {
        this.key = key; this.unit = unit; this.description = description;
    }
}
