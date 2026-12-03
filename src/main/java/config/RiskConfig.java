package config;

import java.time.Duration;

public class RiskConfig{

    private final int transactionLimit;
    private final Duration timeWindow;

/**
     * Constructs a RiskConfig with the specified transaction limit and time window.
     *
     * @param transactionLimit the maximum number of transactions allowed within the time window
     * @param timeWindow the duration of the time window for evaluating transaction limits
     * @throws IllegalArgumentException if transactionLimit is less than 1 or if timeWindow is null, zero, or negative
     */
    public RiskConfig(int transactionLimit, Duration timeWindow) {

        if(transactionLimit < 1) {
            throw new IllegalArgumentException("Transaction limit must be atleast 1.");
        }

        if(timeWindow == null || timeWindow.isZero() || timeWindow.isNegative()) {
            throw new IllegalArgumentException("Time window must be positive.");
        }

        this.transactionLimit = transactionLimit;
        this.timeWindow = timeWindow;
    }

    public int getTransactionLimit() {
        return transactionLimit;
    }

    public Duration getTimeWindow() {
        return timeWindow;
    }
}