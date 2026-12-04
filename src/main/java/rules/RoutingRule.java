package rules;

import domain.Transaction;

import java.util.Optional;

/**
 * A rule that may influence which payment provider is selected (Capstone 3).
 */
public interface RoutingRule {

    enum Type {
        BANK_SUPPORT,
        PROVIDER_SELECTION,
        FALLBACK
    }

    /**
     * @param transaction the transaction being routed
     * @return true if this rule applies to the transaction
     */
    boolean matches(Transaction transaction);

    Type type();

    String ruleId();

    default Optional<String> providerId(Transaction transaction) {
        return Optional.empty();
    }

    /**
     * Lower numbers are evaluated first within a rule type.
     *
     * @return priority value for ordering rules
     */
    int priority();
}
