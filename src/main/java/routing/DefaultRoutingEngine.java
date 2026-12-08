package routing;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import config.RoutingConfig;
import domain.Transaction;
import providers.PaymentProvider;
import rules.RoutingRule;

public class DefaultRoutingEngine implements RoutingEngine {

    private final List<RoutingRule> rules;
    private final List<PaymentProvider> providers;
    private final RoutingConfig config;
    private final DecisionLogger decisionLogger;

    public DefaultRoutingEngine(
            List<RoutingRule> rules,
            List<PaymentProvider> providers,
            RoutingConfig config,
            DecisionLogger decisionLogger) {
        this.rules = new ArrayList<>(Objects.requireNonNull(rules, "Rules cannot be null"));
        this.providers = new ArrayList<>(Objects.requireNonNull(providers, "Providers cannot be null"));
        this.config = Objects.requireNonNull(config, "RoutingConfig cannot be null");
        this.decisionLogger = Objects.requireNonNull(decisionLogger, "DecisionLogger cannot be null");

        Set<String> ruleIds = new HashSet<>();
        for (RoutingRule rule : this.rules) {
            Objects.requireNonNull(rule, "Routing rule cannot be null");
            String ruleId = Objects.requireNonNull(rule.ruleId(), "Routing rule ID cannot be null");
            if (ruleId.isBlank()) {
                throw new IllegalArgumentException("Routing rule ID cannot be blank");
            }
            if (!ruleIds.add(ruleId)) {
                throw new IllegalArgumentException("Duplicate routing rule ID: " + ruleId);
            }
        }
        Set<String> providerIds = new HashSet<>();
        for (PaymentProvider provider : this.providers) {
            Objects.requireNonNull(provider, "Payment provider cannot be null");
            String providerId = Objects.requireNonNull(provider.getProviderId(), "Provider ID cannot be null");
            if (providerId.isBlank()) {
                throw new IllegalArgumentException("Provider ID cannot be blank");
            }
            if (!providerIds.add(providerId)) {
                throw new IllegalArgumentException("Duplicate provider ID: " + providerId);
            }
        }
        if (this.rules.stream().filter(rule -> rule.type() == RoutingRule.Type.BANK_SUPPORT).count() != 1) {
            throw new IllegalArgumentException("Exactly one bank support rule must be configured");
        }

        this.rules.sort(Comparator.comparingInt(RoutingRule::priority).thenComparing(RoutingRule::ruleId));
    }

    private boolean supportsBank(PaymentProvider provider, Transaction transaction) {
        if (provider == null || transaction == null) {
            return false;
        }

        Set<String> supportedBanks = config.getSupportedBanks().get(provider.getProviderId());
        return supportedBanks != null && supportedBanks.stream()
                .filter(Objects::nonNull)
                .anyMatch(bank -> bank.equalsIgnoreCase(transaction.getBank()));
    }

    private PaymentProvider findProvider(String providerId) {
        if (providerId == null) {
            return null;
        }
        return providers.stream()
                .filter(provider -> providerId.equals(provider.getProviderId()))
                .findFirst()
                .orElse(null);
    }

    private PaymentProvider findAlternativeProvider(Transaction transaction, Set<String> primaryProviderIds) {
        for (String providerId : config.getProviderPriority()) {
            if (providerId == null || primaryProviderIds.contains(providerId)) {
                continue;
            }

            PaymentProvider provider = findProvider(providerId);
            if (provider != null && supportsBank(provider, transaction) && provider.isAvailable()) {
                return provider;
            }
        }
        return null;
    }

    private RouteDecision log(RouteDecision decision) {
        decisionLogger.log(decision);
        return decision;
    }

    @Override
    public RouteDecision route(Transaction transaction) {
        if (transaction == null) {
            return log(new RouteDecision(
                    null,
                    "Transaction cannot be null",
                    List.of("INPUT_VALIDATION"),
                    false,
                    null));
        }

        List<String> appliedRules = new ArrayList<>();
        RoutingRule bankSupportRule = rules.stream()
                .filter(rule -> rule.type() == RoutingRule.Type.BANK_SUPPORT)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Bank support rule is not configured"));

        appliedRules.add(bankSupportRule.ruleId());
        if (!bankSupportRule.matches(transaction, providers)) {
            return log(new RouteDecision(
                    null,
                    "Unsupported bank: " + transaction.getBank(),
                    appliedRules,
                    false,
                    transaction.getTransactionReference()));
        }

        List<String> primaryFailures = new ArrayList<>();
        Set<String> primaryProviderIds = new HashSet<>();
        for (RoutingRule rule : rules) {
            if (rule.type() != RoutingRule.Type.PROVIDER_SELECTION) {
                continue;
            }

            appliedRules.add(rule.ruleId());
            if (!rule.matches(transaction)) {
                continue;
            }
            String providerId = Optional.ofNullable(rule.providerId(transaction))
                    .flatMap(provider -> provider)
                    .filter(id -> !id.isBlank())
                    .orElseThrow(() -> new IllegalStateException(
                            "Provider selection rule returned no provider: " + rule.ruleId()));
            primaryProviderIds.add(providerId);
            PaymentProvider provider = findProvider(providerId);
            if (provider == null) {
                primaryFailures.add(rule.ruleId() + " selected unconfigured provider " + providerId);
                continue;
            }
            if (!supportsBank(provider, transaction)) {
                primaryFailures.add(providerId + " does not support bank " + transaction.getBank());
                continue;
            }
            appliedRules.add("PROVIDER_AVAILABILITY");
            if (!provider.isAvailable()) {
                primaryFailures.add(providerId + " is unavailable");
                continue;
            }

            String reason = primaryFailures.isEmpty()
                    ? rule.ruleId() + " selected " + providerId
                            + " (priority " + rule.priority() + "); bank support and availability checks passed."
                    : "Higher-priority rule(s) could not route the transaction: "
                            + String.join("; ", primaryFailures)
                            + ". " + rule.ruleId() + " selected " + providerId + ".";
            return log(new RouteDecision(
                    provider, reason, appliedRules, false, transaction.getTransactionReference()));
        }

        List<String> matchedFallbackRuleIds = new ArrayList<>();
        for (RoutingRule rule : rules) {
            if (rule.type() == RoutingRule.Type.FALLBACK) {
                appliedRules.add(rule.ruleId());
                if (rule.matches(transaction)) {
                    matchedFallbackRuleIds.add(rule.ruleId());
                }
            }
        }

        PaymentProvider alternativeProvider = matchedFallbackRuleIds.isEmpty()
                ? null
                : findAlternativeProvider(transaction, primaryProviderIds);
        if (alternativeProvider != null) {
            appliedRules.add("PROVIDER_AVAILABILITY");
            String primaryReason = primaryFailures.isEmpty()
                    ? "No primary provider rule matched"
                    : "No primary provider qualified: " + String.join("; ", primaryFailures);
            return log(new RouteDecision(
                    alternativeProvider,
                    primaryReason + ". Fallback rule " + matchedFallbackRuleIds.get(0)
                            + " selected " + alternativeProvider.getProviderId()
                            + " using configured provider priority.",
                    appliedRules,
                    true,
                    transaction.getTransactionReference()));
        }

        String primaryReason = primaryFailures.isEmpty()
                ? "No primary provider rule matched"
                : "No primary provider qualified: " + String.join("; ", primaryFailures);
        String fallbackReason = matchedFallbackRuleIds.isEmpty()
                ? " No fallback rule matched."
                : " No eligible fallback provider is available for bank " + transaction.getBank() + ".";
        return log(new RouteDecision(
                null,
                primaryReason + "." + fallbackReason,
                appliedRules,
                false,
                transaction.getTransactionReference()));
    }
}
