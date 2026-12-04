package com.acme.invoicing.pricing;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Evaluates {@code /rules/discounts.js} without a script engine.
 * The file is the rule text: a base rate from the subtotal, then a unit bonus.
 */
public class DiscountRules implements DiscountPolicy {
    public static final String DEFAULT_RESOURCE = "/rules/discounts.js";

    private static final Pattern RULE = Pattern.compile(
            "function\\s+discountRate\\s*\\(\\s*subtotal\\s*,\\s*units\\s*\\)\\s*\\{"
                    + ".*?subtotal\\s*>=\\s*(?<high>\\d+(?:\\.\\d+)?).*?rate\\s*=\\s*(?<highRate>\\d+\\.\\d+)"
                    + ".*?subtotal\\s*>=\\s*(?<low>\\d+(?:\\.\\d+)?).*?rate\\s*=\\s*(?<lowRate>\\d+\\.\\d+)"
                    + ".*?units\\s*>=\\s*(?<units>\\d+).*?rate\\s*=\\s*rate\\s*\\+\\s*(?<bonus>\\d+\\.\\d+)"
                    + ".*?Math\\.round\\s*\\(\\s*rate\\s*\\*\\s*100\\s*\\)\\s*/\\s*100\\s*;",
            Pattern.DOTALL);

    private final BigDecimal highAmount;
    private final BigDecimal lowAmount;
    private final BigDecimal highRate;
    private final BigDecimal lowRate;
    private final int bulkUnits;
    private final BigDecimal bulkBonus;

    private DiscountRules(BigDecimal highAmount, BigDecimal lowAmount, BigDecimal highRate, BigDecimal lowRate,
            int bulkUnits, BigDecimal bulkBonus) {
        this.highAmount = highAmount;
        this.lowAmount = lowAmount;
        this.highRate = highRate;
        this.lowRate = lowRate;
        this.bulkUnits = bulkUnits;
        this.bulkBonus = bulkBonus;
    }

    public static DiscountRules fromClasspath(String resource) {
        try (InputStream in = DiscountRules.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new IllegalStateException("Missing rules resource " + resource);
            }
            return parse(new String(in.readAllBytes(), StandardCharsets.UTF_8), resource);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load rules " + resource, e);
        }
    }

    static DiscountRules parse(String text, String resource) {
        Matcher match = RULE.matcher(text);
        if (!match.find()) {
            throw new IllegalStateException("Cannot load rules " + resource);
        }
        BigDecimal high = decimal(match.group("high"));
        BigDecimal low = decimal(match.group("low"));
        if (high.compareTo(low) <= 0) {
            throw new IllegalStateException("Cannot load rules " + resource);
        }
        return new DiscountRules(high, low, decimal(match.group("highRate")), decimal(match.group("lowRate")),
                Integer.parseInt(match.group("units")), decimal(match.group("bonus")));
    }

    private static BigDecimal decimal(String literal) {
        return new BigDecimal(literal);
    }

    @Override
    public BigDecimal rateFor(BigDecimal subtotal, int units) {
        // The rule text compares the subtotal as a JavaScript number.
        double amount = subtotal.doubleValue();
        BigDecimal rate = BigDecimal.ZERO;
        if (amount >= highAmount.doubleValue()) {
            rate = highRate;
        } else if (amount >= lowAmount.doubleValue()) {
            rate = lowRate;
        }
        if (units >= bulkUnits) {
            rate = rate.add(bulkBonus);
        }
        // Same rounding the previous engine applied: round to cents, then scale 2.
        BigDecimal cents = rate.multiply(new BigDecimal("100"));
        BigDecimal rounded = new BigDecimal(cents.setScale(0, RoundingMode.HALF_UP).toPlainString());
        return rounded.divide(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP);
    }
}
