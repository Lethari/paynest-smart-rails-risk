package domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;


public class Transaction {

    private final BigDecimal amount;
    private final String bank;
    private final Instant timestamp;

    public Transaction(BigDecimal amount, String bank, Instant timestamp) {

        // Validate input parameters
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        if (bank == null || bank.isBlank()) {
            throw new IllegalArgumentException("Bank must not be null or blank");
        }

        this.amount = amount;
        this.bank = bank.trim();
        this.timestamp = Objects.requireNonNull(timestamp, "Timestamp must not be null");
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getBank() {
        return bank;
    }

    public Instant getTimestamp() {
        return timestamp;
    }
}