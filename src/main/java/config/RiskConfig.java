package config;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Objects;

public class RiskConfig {

    private final int transactionLimit;
    private final Duration timeWindow;
    private final BigDecimal lowRiskLimit;
    private final BigDecimal mediumRiskLimit;

    public RiskConfig(int transactionLimit, Duration timeWindow) {
        this(
                transactionLimit,
                timeWindow,
                new BigDecimal("1000.00"),
                new BigDecimal("10000.00"));
    }

    public RiskConfig(
            int transactionLimit,
            Duration timeWindow,
            BigDecimal lowRiskLimit,
            BigDecimal mediumRiskLimit) {
        if (transactionLimit < 1) {
            throw new IllegalArgumentException("Transaction limit must be at least 1.");
        }
        if (timeWindow == null || timeWindow.isZero() || timeWindow.isNegative()) {
            throw new IllegalArgumentException("Time window must be positive.");
        }
        Objects.requireNonNull(lowRiskLimit, "Low risk limit cannot be null");
        Objects.requireNonNull(mediumRiskLimit, "Medium risk limit cannot be null");
        if (lowRiskLimit.signum() < 0 || mediumRiskLimit.compareTo(lowRiskLimit) <= 0) {
            throw new IllegalArgumentException(
                    "Risk limits must be non-negative and the medium limit must exceed the low limit.");
        }

        this.transactionLimit = transactionLimit;
        this.timeWindow = timeWindow;
        this.lowRiskLimit = lowRiskLimit;
        this.mediumRiskLimit = mediumRiskLimit;
    }

    public int getTransactionLimit() {
        return transactionLimit;
    }

    public Duration getTimeWindow() {
        return timeWindow;
    }

    public BigDecimal getLowRiskLimit() {
        return lowRiskLimit;
    }

    public BigDecimal getMediumRiskLimit() {
        return mediumRiskLimit;
    }
}