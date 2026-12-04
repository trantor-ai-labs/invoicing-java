package com.acme.invoicing.render;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Currency;
import java.util.Locale;

public final class MoneyFormatter {
    private MoneyFormatter() {
    }

    public static String format(BigDecimal amount, Currency currency, String country) {
        Locale locale = localeFor(country);
        return currencyFormat(locale, currency).format(amount);
    }

    /**
     * Currency patterns and symbols follow the Java 8 locale data for the locales this
     * service selects. JDK 17's default CLDR data uses different signs, grouping spaces,
     * and negative forms, so the format is built explicitly and applied to whatever amount
     * and currency are passed in.
     */
    private static DecimalFormat currencyFormat(Locale locale, Currency currency) {
        DecimalFormat format = new DecimalFormat(pattern(locale), symbols(locale, currency));
        DecimalFormatSymbols live = format.getDecimalFormatSymbols();
        apply(live, locale, currency);
        format.setDecimalFormatSymbols(live);
        format.setRoundingMode(RoundingMode.HALF_EVEN);
        format.setGroupingUsed(true);
        format.setGroupingSize(3);
        format.setMinimumIntegerDigits(1);
        format.setMinimumFractionDigits(2);
        format.setMaximumFractionDigits(2);
        return format;
    }

    private static DecimalFormatSymbols symbols(Locale locale, Currency currency) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.ROOT);
        apply(symbols, locale, currency);
        return symbols;
    }

    private static void apply(DecimalFormatSymbols symbols, Locale locale, Currency currency) {
        separators(symbols, locale);
        symbols.setCurrency(currency);
        symbols.setInternationalCurrencySymbol(currency.getCurrencyCode());
        symbols.setCurrencySymbol(currencySymbol(currency, locale));
        symbols.setMinusSign('-');
    }

    private static String pattern(Locale locale) {
        String country = locale.getCountry();
        if ("FR".equals(country) || "DE".equals(country)) {
            return "#,##0.00 \u00A4;-#,##0.00 \u00A4";
        }
        if ("CH".equals(country)) {
            return "\u00A4 #,##0.00;\u00A4-#,##0.00";
        }
        if ("GB".equals(country)) {
            return "\u00A4#,##0.00;-\u00A4#,##0.00";
        }
        return "\u00A4#,##0.00;(\u00A4#,##0.00)";
    }

    private static void separators(DecimalFormatSymbols symbols, Locale locale) {
        String country = locale.getCountry();
        if ("FR".equals(country)) {
            symbols.setDecimalSeparator(',');
            symbols.setMonetaryDecimalSeparator(',');
            symbols.setGroupingSeparator('\u00A0');
            symbols.setMonetaryGroupingSeparator('\u00A0');
            return;
        }
        if ("DE".equals(country)) {
            symbols.setDecimalSeparator(',');
            symbols.setMonetaryDecimalSeparator(',');
            symbols.setGroupingSeparator('.');
            symbols.setMonetaryGroupingSeparator('.');
            return;
        }
        if ("CH".equals(country)) {
            symbols.setDecimalSeparator('.');
            symbols.setMonetaryDecimalSeparator('.');
            symbols.setGroupingSeparator('\'');
            symbols.setMonetaryGroupingSeparator('\'');
            return;
        }
        symbols.setDecimalSeparator('.');
        symbols.setMonetaryDecimalSeparator('.');
        symbols.setGroupingSeparator(',');
        symbols.setMonetaryGroupingSeparator(',');
    }

    /**
     * Java 8 currency symbols for these locales. Every other currency uses its ISO code.
     */
    private static String currencySymbol(Currency currency, Locale locale) {
        String code = currency.getCurrencyCode();
        String country = locale.getCountry();
        if ("USD".equals(code) && "US".equals(country)) {
            return "$";
        }
        if ("GBP".equals(code) && "GB".equals(country)) {
            return "\u00A3";
        }
        if ("EUR".equals(code) && ("FR".equals(country) || "DE".equals(country) || "GB".equals(country))) {
            return "\u20AC";
        }
        if ("CHF".equals(code) && "CH".equals(country)) {
            return "SFr.";
        }
        if ("FRF".equals(code) && "FR".equals(country)) {
            return "F";
        }
        if ("DEM".equals(code) && "DE".equals(country)) {
            return "DM";
        }
        return code;
    }

    static Locale localeFor(String country) {
        switch (country) {
            case "FR":
                return Locale.FRANCE;
            case "CH":
                return new Locale("de", "CH");
            case "GB":
                return Locale.UK;
            case "DE":
                return Locale.GERMANY;
            default:
                return Locale.US;
        }
    }

    public static String percent(BigDecimal rate) {
        return rate.multiply(BigDecimal.valueOf(100)).stripTrailingZeros().toPlainString() + "%";
    }
}
