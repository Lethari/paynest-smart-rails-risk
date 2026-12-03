package rules;

import java.math.BigDecimal;
import java.util.Objects;

import config.RoutingConfig;
import domain.Transaction;

public class AmountRoutingRule extends AbstractRoutingRule {

    // This class implements a routing rule based on the transaction amount and configured thresholds.
    private final RoutingConfig config;

    public AmountRoutingRule(int priority, RoutingConfig config) {
        super(priority);
        this.config = Objects.requireNonNull(config, "RoutingConfig must not be null");
    }

    @Override
    public boolean matches(Transaction transaction) {
        
        Objects.requireNonNull(transaction, "Transaction cannot be null");

        BigDecimal threshold = config.getThresholds().get(RoutingConfig.LOW_AMOUNTS);

        if (threshold == null) {
            throw new IllegalStateException("Threshold for LOW_AMOUNTS is not configured");
        }
        return transaction.getAmount().compareTo(threshold) <= 0;
    }
}