package domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;


public class Transaction {

    private final BigDecimal amount;
    private final String bank;
    private final Instant timestamp;
    private final String customerId;
    private final String transactionReference;

    public Transaction(String transactionReference, BigDecimal amount, String bank, String customerId, Instant timestamp) {

        if (transactionReference == null || transactionReference.isBlank()) {
            throw new IllegalArgumentException("Transaction reference must not be null or blank");
        }
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Transaction amount must be greater than zero");
        }
        if (bank == null || bank.isBlank()) {
            throw new IllegalArgumentException("Bank must not be null or blank");
        }
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("Customer ID must not be null or blank");
        }

        this.transactionReference = transactionReference.trim();
        this.amount = amount;
        this.bank = bank.trim();
        this.customerId = customerId.trim();
        this.timestamp = Objects.requireNonNull(timestamp, "Timestamp must not be null");
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getTransactionReference() {
        return transactionReference;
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