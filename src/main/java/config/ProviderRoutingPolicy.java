package config;

import java.math.BigDecimal;

public record ProviderRoutingPolicy(
        String ruleId,
        int priority,
        String providerId,
        BigDecimal minimumAmount,
        boolean minimumInclusive,
        BigDecimal maximumAmount,
        boolean maximumInclusive) {

    public ProviderRoutingPolicy {
        if (ruleId == null || ruleId.isBlank()) {
            throw new IllegalArgumentException("Rule ID must not be null or blank");
        }
        if (providerId == null || providerId.isBlank()) {
            throw new IllegalArgumentException("Provider ID must not be null or blank");
        }
        if ((minimumAmount != null && minimumAmount.signum() < 0)
                || (maximumAmount != null && maximumAmount.signum() < 0)) {
            throw new IllegalArgumentException("Amount bounds must not be negative");
        }
        if (minimumAmount != null && maximumAmount != null) {
            int comparison = minimumAmount.compareTo(maximumAmount);
            if (comparison > 0
                    || comparison == 0 && !(minimumInclusive && maximumInclusive)) {
                throw new IllegalArgumentException("Amount range must not be empty");
            }
        }
    }

    public boolean matches(BigDecimal amount) {
        if (minimumAmount != null) {
            int comparison = amount.compareTo(minimumAmount);
            if (comparison < 0 || comparison == 0 && !minimumInclusive) {
                return false;
            }
        }
        if (maximumAmount != null) {
            int comparison = amount.compareTo(maximumAmount);
            if (comparison > 0 || comparison == 0 && !maximumInclusive) {
                return false;
            }
        }
        return true;
    }
}
