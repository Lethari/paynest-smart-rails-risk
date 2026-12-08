package rules;

import java.util.List;
import java.util.Objects;
import java.util.Set;

import config.RoutingConfig;
import domain.Transaction;
import providers.PaymentProvider;

public class BankSupportRule extends AbstractRoutingRule {

    private final RoutingConfig config;

    public BankSupportRule(int priority, RoutingConfig config) {
        super(priority);
        this.config = Objects.requireNonNull(config, "RoutingConfig cannot be null");
    }

    @Override
    public boolean matches(Transaction transaction) {
        Objects.requireNonNull(transaction, "Transaction cannot be null");
        return isSupportedByConfiguredProvider(transaction, config.getSupportedBanks().keySet());
    }

    @Override
    public boolean matches(Transaction transaction, List<PaymentProvider> providers) {
        Objects.requireNonNull(transaction, "Transaction cannot be null");
        Objects.requireNonNull(providers, "Providers cannot be null");
        return isSupportedByConfiguredProvider(
                transaction,
                providers.stream()
                        .filter(Objects::nonNull)
                        .map(PaymentProvider::getProviderId)
                        .filter(Objects::nonNull)
                        .toList());
    }

    private boolean isSupportedByConfiguredProvider(Transaction transaction, Iterable<String> providerIds) {
        String bank = transaction.getBank();
        for (String providerId : providerIds) {
            Set<String> banks = config.getSupportedBanks().get(providerId);
            if (banks != null && banks.stream()
                    .filter(Objects::nonNull)
                    .anyMatch(supportedBank -> supportedBank.equalsIgnoreCase(bank))) {
                return true;
            }
        }
        return false;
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