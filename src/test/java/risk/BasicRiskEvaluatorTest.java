package risk;


import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import domain.Transaction;


public class BasicRiskEvaluatorTest {

    private BasicRiskEvaluator evaluator;

    @BeforeEach
    void setUp() {
        evaluator = new BasicRiskEvaluator();
    }

    @Test
    void shouldReturnLowRiskForSmallTransaction() {
        Transaction transaction = new Transaction( new BigDecimal("500.00"), "FNB", Instant.now());
        RiskLevel result = evaluator.evaluate(transaction);
        assertEquals(RiskLevel.LOW,result);
    }

    //test at boundary
    @Test
    void shouldReturnLowRiskForAmountEqualToOneThousand() {
        Transaction transaction = new Transaction(new BigDecimal("1000.00"), "FNB", Instant.now());
        RiskLevel result = evaluator.evaluate(transaction);
        assertEquals(RiskLevel.LOW,result);
    }

    //test upper medium boundary
    @Test
    void shouldReturnMediumRiskForTransactionAboveOneThousand() {
        Transaction transaction = new Transaction(new BigDecimal("5000.00"), "FNB", Instant.now());
        RiskLevel result = evaluator.evaluate(transaction);
        assertEquals(RiskLevel.MEDIUM,result);
    }

    @Test
    void shouldReturnMediumRiskForAmountEqualToTenThousand() {
        Transaction transaction = new Transaction(new BigDecimal("10000.00"), "FNB", Instant.now());
        RiskLevel result = evaluator.evaluate(transaction);
        assertEquals(RiskLevel.MEDIUM,result);
    }

    //Higher value transaction
    @Test
    void shouldReturnHighRiskForTransactionAboveTenThousand() {
        Transaction transaction = new Transaction(new BigDecimal("15000.00"), "FNB", Instant.now());
        RiskLevel result = evaluator.evaluate(transaction);
        assertEquals(RiskLevel.HIGH,result);
    }

    //test immediately above boundary
    @Test
    void shouldReturnHighRiskForAmountAboveTenThousand() {
        Transaction transaction = new Transaction(new BigDecimal("10000.01"), "FNB", Instant.now());
        RiskLevel result = evaluator.evaluate(transaction);
        assertEquals(RiskLevel.HIGH,result);
    }
}
