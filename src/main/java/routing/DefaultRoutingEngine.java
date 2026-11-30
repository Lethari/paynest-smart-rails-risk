package routing;

import routing.PaymentProvider;
import domain.Transaction;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Skeleton routing engine (Capstone 3 — students implement policy).
 */
public class DefaultRoutingEngine implements RoutingEngine {

    private final List<?> rules;
    private final List<PaymentProvider> providers;

    public DefaultRoutingEngine(List<?> rules, List<PaymentProvider> providers) {
        this.rules = new ArrayList<>(rules);
        this.providers = new ArrayList<>(providers);
    }

    @Override
    public RouteDecision route(Transaction transaction) {
        // TODO: Select provider based on matching rules
        PaymentProvider placeholder = null;
        for (PaymentProvider provider : providers) {
            placeholder = provider;
            break;
        }

        // TODO: Implement fallback logic when no provider is suitable
        return new RouteDecision(
                placeholder,
                "TODO: routing not implemented",
                List.of(),
                false);
    }
}