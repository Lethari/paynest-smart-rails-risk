package rules;

import java.util.Objects;
import java.util.Optional;

import config.ProviderRoutingPolicy;
import domain.Transaction;

public class ConfiguredProviderRule extends AbstractRoutingRule {

    private final ProviderRoutingPolicy policy;

    public ConfiguredProviderRule(ProviderRoutingPolicy policy) {
        super(Objects.requireNonNull(policy, "Provider routing policy cannot be null").priority());
        this.policy = policy;
    }

    @Override
    public boolean matches(Transaction transaction) {
        Objects.requireNonNull(transaction, "Transaction cannot be null");
        return policy.matches(transaction.getAmount());
    }

    @Override
    public Type type() {
        return Type.PROVIDER_SELECTION;
    }

    @Override
    public String ruleId() {
        return policy.ruleId();
    }

    @Override
    public Optional<String> providerId(Transaction transaction) {
        Objects.requireNonNull(transaction, "Transaction cannot be null");
        return Optional.of(policy.providerId());
    }
}
