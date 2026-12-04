package com.acme.invoicing.pricing;

import org.junit.Test;

public class DiscountRulesTest {
    @Test(expected = IllegalStateException.class)
    public void aRuleThatIsNotTheDiscountFunctionFails() {
        DiscountRules.parse("function other() { return 1; }", "inline");
    }
}
