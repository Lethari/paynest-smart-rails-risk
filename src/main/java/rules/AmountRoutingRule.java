package rules;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

import config.RoutingConfig;
import domain.Transaction;

public class AmountRoutingRule extends AbstractRoutingRule {

    private final RoutingConfig config;
    private final String amountCategory;

    public AmountRoutingRule(int priority, RoutingConfig config) {
        this(priority, config, RoutingConfig.LOW_AMOUNTS);
    }

    public AmountRoutingRule(int priority, RoutingConfig config, String amountCategory) {
        super(priority);
        this.config = Objects.requireNonNull(config, "RoutingConfig must not be null");
        if (!RoutingConfig.LOW_AMOUNTS.equals(amountCategory)
                && !RoutingConfig.OTHER_AMOUNTS.equals(amountCategory)) {
            throw new IllegalArgumentException("Unknown amount category: " + amountCategory);
        }
        this.amountCategory = amountCategory;
    }

    @Override
    public boolean matches(Transaction transaction) {
        Objects.requireNonNull(transaction, "Transaction cannot be null");

        BigDecimal threshold = config.getThresholds().get(RoutingConfig.LOW_AMOUNTS);

        if (threshold == null || threshold.signum() < 0) {
            throw new IllegalStateException("Threshold for LOW_AMOUNTS is not configured");
        }
        int comparison = transaction.getAmount().compareTo(threshold);
        return RoutingConfig.LOW_AMOUNTS.equals(amountCategory)
                ? comparison <= 0
                : comparison > 0;
    }

    @Override
    public Type type() {
        return Type.PROVIDER_SELECTION;
    }

    @Override
    public String ruleId() {
        return RoutingConfig.LOW_AMOUNTS.equals(amountCategory)
                ? "AMOUNT_ROUTING"
                : "OTHER_AMOUNT_ROUTING";
    }

    @Override
    public Optional<String> providerId(Transaction transaction) {
        Objects.requireNonNull(transaction, "Transaction cannot be null");

        BigDecimal threshold = config.getThresholds().get(RoutingConfig.LOW_AMOUNTS);
        if (threshold == null || threshold.signum() < 0) {
            throw new IllegalStateException("Threshold for LOW_AMOUNTS is not configured");
        }

        String providerId = config.getAmountProviderMapping().get(amountCategory);
        if (providerId == null || providerId.isBlank()) {
            throw new IllegalStateException(
                    "No provider configured for amount category: " + amountCategory);
        }
        return Optional.of(providerId);
    }
}