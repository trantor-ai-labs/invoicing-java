package com.acme.invoicing;

import static org.junit.Assert.assertEquals;

import java.math.BigDecimal;
import java.util.Currency;

import org.junit.Test;

import com.acme.invoicing.render.MoneyFormatter;

public class MoneyFormatTest {
    @Test
    public void keepsJava8CurrencyShapesForAnyAmount() {
        assertMoney("US", "USD", "-41.63", "($41.63)");
        assertMoney("US", "USD", "1234.5", "$1,234.50");
        assertMoney("US", "USD", "1.005", "$1.00");
        assertMoney("US", "USD", "1.015", "$1.02");
        assertMoney("US", "USD", "-0.001", "($0.00)");
        assertMoney("US", "CHF", "-1", "(CHF1.00)");
        assertMoney("XX", "USD", "-41.63", "($41.63)");
        assertMoney("FR", "EUR", "-41.63", "-41,63 \u20AC");
        assertMoney("FR", "EUR", "1000", "1\u00A0000,00 \u20AC");
        assertMoney("FR", "EUR", "1234567.895", "1\u00A0234\u00A0567,90 \u20AC");
        assertMoney("FR", "USD", "10.5", "10,50 USD");
        assertMoney("FR", "JPY", "1.015", "1,02 JPY");
        assertMoney("CH", "CHF", "-345.40", "SFr.-345.40");
        assertMoney("CH", "CHF", "1000", "SFr. 1'000.00");
        assertMoney("CH", "CHF", "-0.001", "SFr.-0.00");
        assertMoney("CH", "USD", "-41.63", "USD-41.63");
        assertMoney("GB", "GBP", "-1", "-\u00A31.00");
        assertMoney("GB", "EUR", "1000", "\u20AC1,000.00");
        assertMoney("GB", "GBP", "1.005", "\u00A31.00");
        assertMoney("DE", "EUR", "1000", "1.000,00 \u20AC");
        assertMoney("DE", "CHF", "-1", "-1,00 CHF");
    }

    private static void assertMoney(String country, String currency, String amount, String expected) {
        assertEquals(country + " " + currency + " " + amount,
                expected, MoneyFormatter.format(new BigDecimal(amount), Currency.getInstance(currency), country));
    }
}
