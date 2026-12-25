package com.frauddetection.service.rules;

import com.frauddetection.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class HighAmountRuleTest {
    private HighAmountRule highAmountRule;

    @BeforeEach
    void setUp() {
        highAmountRule = new HighAmountRule(new BigDecimal("5000.00"));
    }

    @Test //test higher than threshold
    void shouldTriggerWhenAmountExceedsThreshold() {
        Transaction transaction = new Transaction();
        transaction.setAmount(new BigDecimal("6000.00"));

        assertTrue(highAmountRule.isTriggered(transaction));
    }

    @Test //test lower than threshold
    void shouldNotTriggerWhenAmountIsBelowThreshold() {
        Transaction transaction = new Transaction();
        transaction.setAmount(new BigDecimal("3000.00"));

        assertFalse(highAmountRule.isTriggered(transaction));
    }

    @Test //test equal to threshold
    void shouldNotTriggerWhenAmountEqualsThreshold() {
        Transaction transaction = new Transaction();
        transaction.setAmount(new BigDecimal("5000.00"));

        assertFalse(highAmountRule.isTriggered(transaction));
    }

    @Test //test null
    void shouldNotTriggerWhenAmountIsNull() {
        Transaction transaction = new Transaction();

        assertFalse(highAmountRule.isTriggered(transaction));
    }
}
