package rules;

import domain.Transaction;

// This class represents a fallback routing rule that always matches any transaction.
public class FallbackRule extends AbstractRoutingRule {

    public FallbackRule(int priority) {
        super(priority);
    }

    @Override
    public boolean matches(Transaction transaction) {
        
        return true; // Always matches as a fallback
    }
}