package risk;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import config.RiskConfig;
import domain.Transaction;
import history.InMemoryTxnHistory;


public class RiskConfigTest {

    @Test
    void shouldAcceptCustomTransactionLimitAndTimeWindow() {

        RiskConfig riskConfig = new RiskConfig(4, Duration.ofMinutes(5));

        assertEquals(4, riskConfig.getTransactionLimit());
        assertEquals(Duration.ofMinutes(5), riskConfig.getTimeWindow());
    }
    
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

    @Test
    void shouldRejectTransactionLimitOfZero() {

        assertThrows(
            IllegalArgumentException.class, 
            () -> new RiskConfig(0, Duration.ofMinutes(2)));
    }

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
}
