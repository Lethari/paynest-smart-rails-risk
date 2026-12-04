package rules;

import java.util.Objects;

import config.RoutingConfig;
import domain.Transaction;


public class BankSupportRule extends AbstractRoutingRule {

    // This class implements a routing rule that checks if a transaction's bank is supported by any of the configured payment providers.
    private final RoutingConfig config;

    public BankSupportRule(int priority, RoutingConfig config) {
        super(priority);
        this.config = Objects.requireNonNull(config, "RoutingConfig cannot be null");
    }

    @Override
    public boolean matches(Transaction transaction) {
        
        Objects.requireNonNull(transaction, "Transaction cannot be null");
        String bank = transaction.getBank();
        
        return
        config.getSupportedBanks()
                .values()
                .stream()
                .filter(Objects::nonNull)
                .anyMatch(banks -> banks.stream()
                .filter(Objects::nonNull)
                .anyMatch(supportedBank -> supportedBank.equalsIgnoreCase(bank)));
    }

    @Override
    public Type type() {
        return Type.BANK_SUPPORT;
    }

    @Override
    public String ruleId() {
        return "BANK_SUPPORT";
    }
}