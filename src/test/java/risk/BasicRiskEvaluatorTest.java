package risk;


import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import config.RiskConfig;
import domain.Transaction;
import history.InMemoryTxnHistory;


public class BasicRiskEvaluatorTest {

    private BasicRiskEvaluator evaluator;
    private InMemoryTxnHistory historyProvider;

    @BeforeEach
    void setUp() {
        RiskConfig riskConfig = new RiskConfig(3, Duration.ofMinutes(2));

        historyProvider = new InMemoryTxnHistory();

        evaluator = new BasicRiskEvaluator(historyProvider, riskConfig);
    }

    @Test
    void shouldReturnLowRiskForSmallTransaction() {
        Transaction transaction = new Transaction( new BigDecimal("500.00"), "FNB","CUST-101", Instant.now());
        RiskLevel result = evaluator.evaluate(transaction);
        assertEquals(RiskLevel.LOW,result);
    }

    //test at boundary
    @Test
    void shouldReturnLowRiskForAmountEqualToOneThousand() {
        Transaction transaction = new Transaction(new BigDecimal("1000.00"), "FNB", "CUST-101", Instant.now());
        RiskLevel result = evaluator.evaluate(transaction);
        assertEquals(RiskLevel.LOW,result);
    }

    //test upper medium boundary
    @Test
    void shouldReturnMediumRiskForTransactionAboveOneThousand() {
        Transaction transaction = new Transaction(new BigDecimal("5000.00"), "FNB", "CUST-101", Instant.now());
        RiskLevel result = evaluator.evaluate(transaction);
        assertEquals(RiskLevel.MEDIUM,result);
    }

    @Test
    void shouldReturnMediumRiskForAmountEqualToTenThousand() {
        Transaction transaction = new Transaction(new BigDecimal("10000.00"), "FNB", "CUST-101", Instant.now());
        RiskLevel result = evaluator.evaluate(transaction);
        assertEquals(RiskLevel.MEDIUM,result);
    }

    //Higher value transaction
    @Test
    void shouldReturnHighRiskForTransactionAboveTenThousand() {
        Transaction transaction = new Transaction(new BigDecimal("15000.00"), "FNB", "CUST-101", Instant.now());
        RiskLevel result = evaluator.evaluate(transaction);
        assertEquals(RiskLevel.HIGH,result);
    }

    //test immediately above boundary
    @Test
    void shouldReturnHighRiskForAmountAboveTenThousand() {
        Transaction transaction = new Transaction(new BigDecimal("10000.01"), "FNB", "CUST-101", Instant.now());
        RiskLevel result = evaluator.evaluate(transaction);
        assertEquals(RiskLevel.HIGH,result);
    }

    @Test
    void shouldReturnLowRiskForTwoTransactionsWithinTwoMinutes() {

        Instant firstTime = Instant.parse("2026-12-02T10:00:00Z");
        Instant secondTime = Instant.parse("2026-12-02T10:01:00Z");

        Transaction firstTransaction = new Transaction(
            new BigDecimal("500.00"), "FNB", "CUST-101", firstTime);

        Transaction secondTransaction = new Transaction(
            new BigDecimal("500.00"), "FNB", "CUST-101", secondTime);

        evaluator.evaluate(firstTransaction);

        RiskLevel result = evaluator.evaluate(secondTransaction);

        assertEquals(RiskLevel.LOW, result);
}

@Test
void shouldReturnHighRiskForThreeTransactionsWithinTwoMinutes() {

    Instant firstTime = Instant.parse("2026-12-02T10:00:00Z");
    Instant secondTime = Instant.parse("2026-12-02T10:01:00Z");
    Instant thirdTime = Instant.parse("2026-12-02T10:02:00Z");

    Transaction firstTransaction = new Transaction(
            new BigDecimal("500.00"), "FNB", "CUST-101", firstTime);

    Transaction secondTransaction = new Transaction(
            new BigDecimal("500.00"), "FNB", "CUST-101", secondTime);

    Transaction thirdTransaction = new Transaction(
            new BigDecimal("500.00"), "FNB", "CUST-101", thirdTime);

    evaluator.evaluate(firstTransaction);
    evaluator.evaluate(secondTransaction);

    RiskLevel result = evaluator.evaluate(thirdTransaction);

    assertEquals(RiskLevel.HIGH, result);
}

@Test
void shouldNotTriggerHighRiskForTransactionsOutsideTwoMinuteWindow() {

    Instant firstTime = Instant.parse("2026-12-02T10:00:00Z");
    Instant secondTime = Instant.parse("2026-12-02T10:00:30Z");
    Instant thirdTime = Instant.parse("2026-12-02T10:03:00Z");

    Transaction firstTransaction = new Transaction(
            new BigDecimal("500.00"), "FNB", "CUST-101", firstTime);

    Transaction secondTransaction = new Transaction(
            new BigDecimal("500.00"), "FNB", "CUST-101", secondTime);

    Transaction thirdTransaction = new Transaction(
            new BigDecimal("500.00"), "FNB", "CUST-101", thirdTime);

    evaluator.evaluate(firstTransaction);
    evaluator.evaluate(secondTransaction);

    RiskLevel result = evaluator.evaluate(thirdTransaction);

    assertEquals(RiskLevel.LOW, result);
}

@Test
void shouldEvaluateTransactionFrequencySeparatelyForEachCustomer() {

    Instant firstTime = Instant.parse("2026-12-03T10:00:00Z");
    Instant secondTime = Instant.parse("2026-12-03T10:01:00Z");
    Instant thirdTime = Instant.parse("2026-12-03T10:02:00Z");

    Transaction customerAFirst = new Transaction(
            new BigDecimal("500.00"), "FNB", "CUST-A", firstTime);
    
    Transaction customerASecond = new Transaction(
            new BigDecimal("500.00"), "FNB", "CUST-A", secondTime);
    
    Transaction customerB = new Transaction(
            new BigDecimal("500.00"), "FNB", "CUST-B", thirdTime);
    
    evaluator.evaluate(customerAFirst);
    evaluator.evaluate(customerASecond);

    RiskLevel result = evaluator.evaluate(customerB);

    assertEquals(RiskLevel.LOW, result);
}

}
