package domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;


public class Transaction {

    private final BigDecimal amount;
    private final String bank;
    private final Instant timestamp;
    private final String customerId;

    public Transaction(BigDecimal amount, String bank,String customerId, Instant timestamp) {

        // Validate input parameters
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        if (bank == null || bank.isBlank()) {
            throw new IllegalArgumentException("Bank must not be null or blank");
        }
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("Customer ID must not be null or blank");
        }

        this.amount = amount;
        this.bank = bank.trim();
        this.customerId = customerId.trim();
        this.timestamp = Objects.requireNonNull(timestamp, "Timestamp must not be null");
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getBank() {
        return bank;
    }

    public String getCustomerId() {
        return customerId;
    }

    public Instant getTimestamp() {
        return timestamp;
    }
}