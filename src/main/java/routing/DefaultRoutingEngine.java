package routing;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import config.RoutingConfig;
import domain.Transaction;
import providers.PaymentProvider;
import rules.AmountRoutingRule;
import rules.BankSupportRule;
import rules.FallbackRule;
import rules.RoutingRule;

public class DefaultRoutingEngine implements RoutingEngine {

    private final List<RoutingRule> rules;
    private final List<PaymentProvider> providers;
    private final RoutingConfig config;
    private final DecisionLogger decisionLogger;

    public DefaultRoutingEngine(List<RoutingRule> rules, List<PaymentProvider> providers, RoutingConfig config, DecisionLogger decisionLogger) {
        this.rules = new ArrayList<>(rules);
        this.rules.sort(Comparator.comparingInt(RoutingRule::priority));
        this.providers = new ArrayList<>(providers);
        this.config = Objects.requireNonNull(config, "RoutingConfig cannot be null");
        this.decisionLogger = Objects.requireNonNull(decisionLogger, "DecisionLogger cannot be null");
    }

    // This method checks if a given payment provider supports the bank associated with the transaction.
    private boolean supportsBank(PaymentProvider provider, Transaction transaction) {

        if (provider == null || transaction == null) {
            return false;
        }

        Set<String> supportedBanks = config.getSupportedBanks().get(provider.getProviderId());
        return supportedBanks != null && supportedBanks.stream()
                .anyMatch(bank -> bank != null && bank.equalsIgnoreCase(transaction.getBank()));
    }

    // This method determines the preferred provider based on the transaction amount and configured thresholds.
    private String getPreferredProviderId(Transaction transaction) {

            AmountRoutingRule amountRule = rules.stream()
                .filter(AmountRoutingRule.class::isInstance)
                .map(AmountRoutingRule.class::cast)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Amount routing rule is not configured"));

            String amountCategory = amountRule.matches(transaction)
                ?
            RoutingConfig.LOW_AMOUNTS
                :
            RoutingConfig.OTHER_AMOUNTS;

            String providerId = config.getAmountProviderMapping().get(amountCategory);

                if (providerId == null) {
                    throw new IllegalStateException("No provider configured for amount category: " + amountCategory);
                }
                return providerId;
            }

    // This method finds a provider by its ID from the list of available providers.
    private PaymentProvider findProvider(String providerId) {

        if (providerId == null) {
            return null;
        }

        return providers.stream().filter(provider -> providerId.equals(provider.getProviderId()))
                .findFirst()
                .orElse(null);
    }

    // This method finds an alternative provider if the preferred provider is unavailable or does not support the bank.
    private PaymentProvider findAlternativeProvider(Transaction transaction, String preferredProviderId) {

    for (String providerId : config.getProviderPriority()) {

        if (providerId.equals(preferredProviderId)) {
            continue;
        }

        PaymentProvider provider = findProvider(providerId);

        if (provider != null && supportsBank(provider, transaction) && provider.isAvailable()) {
            return provider;
        }
    }

    return null;
}

    @Override
    public RouteDecision route(Transaction transaction) {

        if (transaction == null) {
            return new RouteDecision(
                    null,
                    "Transaction cannot be null",
                    List.of("INPUT_VALIDATION"),
                    false);
        }

        BankSupportRule bankRule = rules.stream()
                .filter(BankSupportRule.class::isInstance)
                .map(BankSupportRule.class::cast)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Bank support rule is not configured"));

        boolean bankSupported = bankRule.matches(transaction);

        if (!bankSupported) {
            RouteDecision decision = new RouteDecision(
                    null,
                    "Unsupported bank: " + transaction.getBank(),
                    List.of("BANK_SUPPORT"),
                    false);

            decisionLogger.log(decision);
            return decision;
        }
    
        String preferredProviderId = getPreferredProviderId(transaction);

        PaymentProvider preferredProvider = findProvider(preferredProviderId);
        if (preferredProvider != null && supportsBank(preferredProvider, transaction) && preferredProvider.isAvailable()) {
            
            RouteDecision decision = new RouteDecision(
                preferredProvider,
                "Selected " + preferredProviderId + " based on transaction amount and provider availability.",
                List.of(
                    "BANK_SUPPORT",
                    "AMOUNT_ROUTING",
                    "PROVIDER_AVAILABILITY"
                ),
                false
            );
            decisionLogger.log(decision);
            return decision;
        }

    boolean fallbackAllowed = rules.stream()
                    .filter(FallbackRule.class::isInstance)
                    .map(FallbackRule.class::cast)
                    .anyMatch(rule -> rule.matches(transaction));

    PaymentProvider alternativeProvider = findAlternativeProvider(transaction, preferredProviderId);
    if (fallbackAllowed && alternativeProvider != null) {
        RouteDecision decision = new RouteDecision(
                alternativeProvider,
                "Preferred provider was unavailable or unstable. Selected alternative "
                + alternativeProvider.getProviderId() + ".",
                List.of(
                    "BANK_SUPPORT",
                    "AMOUNT_ROUTING",
                    "PROVIDER_AVAILABILITY",
                    "FALLBACK_RULE"
                ),
                true
        );
        decisionLogger.log(decision);
        return decision;
    }

    RouteDecision decision = new RouteDecision(
            null,
            "No available providers currently able to process the transaction."
            + transaction.getBank() + ".",
            List.of(
                "BANK_SUPPORT",
                "AMOUNT_ROUTING",
                "PROVIDER_AVAILABILITY",
                "ALTERNATIVE_PROVIDER"
            ),
            false
    );
    decisionLogger.log(decision);
    return decision;
    }
}