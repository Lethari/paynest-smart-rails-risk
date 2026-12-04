package risk;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import config.RiskConfig;
import domain.Transaction;
import history.InMemoryTxnHistory;


public class RiskConfigTest {

    // Test custom transaction limit and time window
    @Test
    void shouldAcceptCustomTransactionLimitAndTimeWindow() {

        RiskConfig riskConfig = new RiskConfig(4, Duration.ofMinutes(5));

        assertEquals(4, riskConfig.getTransactionLimit());
        assertEquals(Duration.ofMinutes(5), riskConfig.getTimeWindow());
    }
    
    // Test custom velocity threshold
    @Test
    void shouldUseCustomVelocityThreshold() {

        RiskConfig riskConfig = new RiskConfig(4, Duration.ofMinutes(5));

        BasicRiskEvaluator evaluator = new BasicRiskEvaluator(new InMemoryTxnHistory(), riskConfig);

        Transaction first = new Transaction(
            "TXN-020", new BigDecimal("500.00"), "FNB", "CUST-201", Instant.parse("2026-12-03T10:00:00Z"));
        
        Transaction second = new Transaction(
            "TXN-021", new BigDecimal("500.00"), "FNB", "CUST-201", Instant.parse("2026-12-03T10:01:00Z"));
        
        Transaction third = new Transaction(
            "TXN-022", new BigDecimal("500.00"), "FNB", "CUST-201", Instant.parse("2026-12-03T10:02:00Z"));

        Transaction fourth = new Transaction(
            "TXN-023", new BigDecimal("500.00"), "FNB", "CUST-201", Instant.parse("2026-12-03T10:04:00Z"));

        assertEquals(RiskLevel.LOW, evaluator.evaluate(first));
        assertEquals(RiskLevel.LOW, evaluator.evaluate(second));
        assertEquals(RiskLevel.LOW, evaluator.evaluate(third));
        assertEquals(RiskLevel.HIGH, evaluator.evaluate(fourth));
    }

    // Test custom amount thresholds
    @Test
    void shouldUseCustomAmountThresholds() {
        RiskConfig riskConfig = new RiskConfig(
                3,
                Duration.ofMinutes(2),
                new BigDecimal("500.00"),
                new BigDecimal("2000.00"));
        BasicRiskEvaluator evaluator = new BasicRiskEvaluator(new InMemoryTxnHistory(), riskConfig);

        assertEquals(RiskLevel.LOW, evaluator.evaluate(new Transaction(
                "TXN-CUSTOM-LOW", new BigDecimal("500.00"), "FNB", "CUST-CUSTOM",
                Instant.parse("2026-12-03T11:00:00Z"))));
        assertEquals(RiskLevel.MEDIUM, evaluator.evaluate(new Transaction(
                "TXN-CUSTOM-MEDIUM", new BigDecimal("500.01"), "FNB", "CUST-CUSTOM",
                Instant.parse("2026-12-03T11:01:00Z"))));
        assertEquals(RiskLevel.HIGH, evaluator.evaluate(new Transaction(
                "TXN-CUSTOM-HIGH", new BigDecimal("2000.01"), "FNB", "CUST-CUSTOM",
                Instant.parse("2026-12-03T11:02:00Z"))));
    }

    // Test invalid configurations
    @Test
    void shouldRejectTransactionLimitOfZero() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new RiskConfig(0, Duration.ofMinutes(2)));
    }

    // Test invalid configurations
    @Test
    void shouldRejectNegativeTransactionLimit() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new RiskConfig(-1, Duration.ofMinutes(2)));
    }

    @Test
    void shouldRejectZeroTimeWindow() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new RiskConfig(3, Duration.ZERO));
    }

    @Test
    void shouldRejectNegativeTimeWindow() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new RiskConfig(3, Duration.ofMinutes(-2)));
    }

    @Test
    void shouldRejectNullTimeWindow() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new RiskConfig(3, null));
    }

    // Test invalid amount thresholds
    @Test
    void shouldRejectInvalidRiskAmountThresholds() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new RiskConfig(
                        3,
                        Duration.ofMinutes(2),
                        new BigDecimal("-1.00"),
                        new BigDecimal("10000.00")));
        assertThrows(
                IllegalArgumentException.class,
                () -> new RiskConfig(
                        3,
                        Duration.ofMinutes(2),
                        new BigDecimal("1000.00"),
                        new BigDecimal("1000.00")));
    }
}
