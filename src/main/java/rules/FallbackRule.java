package rules;

import java.util.Objects;

import domain.Transaction;

// represents a fallback routing rule that always matches any transaction.
public class FallbackRule extends AbstractRoutingRule {

    public FallbackRule(int priority) {
        super(priority);
    }

    @Override
    public boolean matches(Transaction transaction) {
        Objects.requireNonNull(transaction, "Transaction cannot be null");
        return true; // Always matches as a fallback
    }

    @Override
    public Type type() {
        return Type.FALLBACK;
    }

    @Override
    public String ruleId() {
        return "FALLBACK";
    }
}