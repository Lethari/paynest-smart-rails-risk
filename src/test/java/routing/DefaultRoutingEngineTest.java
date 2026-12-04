package routing;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import config.RoutingConfig;
import domain.Transaction;
import providers.PaymentProvider;
import providers.ProviderA;
import providers.ProviderB;
import rules.AmountRoutingRule;
import rules.BankSupportRule;
import rules.FallbackRule;
import rules.RoutingRule;


class DefaultRoutingEngineTest {

    @Test
    void shouldSelectProviderAForLowAmountFnbTransaction() {

        // Arrange: prepare the routing configuration
        RoutingConfig config = new RoutingConfig();

        PaymentProvider providerA = new ProviderA();
        PaymentProvider providerB = new ProviderB();

        List<RoutingRule> rules = List.of(
                new BankSupportRule(1, config),
                new AmountRoutingRule(2, config),
                new FallbackRule(99)
        );

        DefaultRoutingEngine engine = new DefaultRoutingEngine(
                rules,
                List.of(providerA, providerB),
                config,
                new DecisionLogger()
        );

        Transaction transaction = new Transaction(
                "TXN-001", new BigDecimal("500.00"), "FNB", "CUST-101", Instant.now());

        // Act: ask the routing engine to make a decision
        RouteDecision decision = engine.route(transaction);

        // Assert: verify that Provider A was selected
        assertNotNull(decision.getSelectedProvider());
        assertEquals("PROVIDER_A",
                decision.getSelectedProvider().getProviderId());
        assertFalse(decision.isFallbackUsed());
    }

    @Test
    void shouldSelectProviderBForOtherAmountCapitecTransaction() {
        
        RoutingConfig config = new RoutingConfig();

        ProviderA providerA = new ProviderA();
        ProviderB providerB = new ProviderB();

        //Make Provider B available for test
        providerB.setAvailable(true);

        List<RoutingRule> rules =
                List.of(
                    new BankSupportRule(1, config),
                    new AmountRoutingRule(2, config),
                    new AmountRoutingRule(3, config, RoutingConfig.OTHER_AMOUNTS),
                    new FallbackRule(99));

        DefaultRoutingEngine engine = new DefaultRoutingEngine(
                    rules,
                    List.of(providerA, providerB), config, new DecisionLogger());

        Transaction transaction = new Transaction (
                "TXN-002", new BigDecimal("2500.00"), "CAPITEC", "CUST-101", Instant.now());

        RouteDecision decision = engine.route(transaction);

        assertNotNull(decision.getSelectedProvider());
        assertEquals("PROVIDER_B", decision.getSelectedProvider().getProviderId());
        assertFalse(decision.isFallbackUsed());
    }

    @Test
    void shouldFallbackToProviderBWhenProviderAIsUnavailable() {

        RoutingConfig config = new RoutingConfig();

        ProviderA providerA = new ProviderA();
        ProviderB providerB = new ProviderB();

        //Simulate Provider A being unavailable and Provider B available
        providerA.setAvailable(false);
        providerB.setAvailable(true);

        List<RoutingRule> rules =
            List.of(
                new BankSupportRule(1, config),
                new AmountRoutingRule(2, config),
                new FallbackRule(99)
            );

            DefaultRoutingEngine engine = new DefaultRoutingEngine(
                rules,
                List.of(providerA, providerB),
                config,
                new DecisionLogger()
            );

            Transaction transaction = new Transaction (
                "TXN-003", new BigDecimal("500.00"), "Capitec", "CUST-101", Instant.now());

            RouteDecision decision = engine.route(transaction);
            assertNotNull(decision.getSelectedProvider());
            assertEquals("PROVIDER_B",
                decision.getSelectedProvider().getProviderId());
            assertTrue(decision.isFallbackUsed());
            assertTrue(decision.getReason().contains("does not support bank Capitec"));
            assertFalse(decision.getReason().contains("unavailable or unstable"));
    }

    // Test that the routing engine correctly identifies when no provider can route a transaction
    @Test
    void shouldNotSelectProviderForUnsupportedBank() {
        
        RoutingConfig config = new RoutingConfig();
        ProviderA providerA = new ProviderA();
        ProviderB providerB = new ProviderB();

        List<RoutingRule> rules = List.of(
            new BankSupportRule(1, config),
            new AmountRoutingRule(2, config),
            new FallbackRule(99)
    );

        DefaultRoutingEngine engine = new DefaultRoutingEngine(
            rules,
            List.of(providerA, providerB),
            config,
            new DecisionLogger()
    );

        Transaction transaction = new Transaction(
            "TXN-004", new BigDecimal("500.00"), "UNKNOWN_BANK", "CUST-101", Instant.now());

        RouteDecision decision = engine.route(transaction);
        assertNull(decision.getSelectedProvider());
        assertFalse(decision.isFallbackUsed());
        assertTrue(decision.getReason().contains("Unsupported bank"));
    }

    // Test that the routing engine correctly identifies when no provider is available
    @Test
    void shouldEvaluateProviderRulesInPriorityOrderAndSkipIneligibleCandidates() {
        RoutingConfig config = new RoutingConfig();
        ProviderA providerA = new ProviderA();
        ProviderB providerB = new ProviderB();
        providerB.setAvailable(true);

        DefaultRoutingEngine engine = new DefaultRoutingEngine(
                List.of(
                        new AmountRoutingRule(10, config),
                        new StaticProviderRule("PREFERRED_B", 2, "PROVIDER_B"),
                        new BankSupportRule(99, config),
                        new StaticProviderRule("SUPPORTED_A", 3, "PROVIDER_A"),
                        new AmountRoutingRule(11, config, RoutingConfig.OTHER_AMOUNTS),
                        new FallbackRule(1)),
                List.of(providerA, providerB),
                config,
                new DecisionLogger());

        RouteDecision decision = engine.route(new Transaction(
                "TXN-PRIORITY", new BigDecimal("1500.00"), "FNB", "CUST-PRIORITY", Instant.now()));

        assertEquals("PROVIDER_A", decision.getSelectedProvider().getProviderId());
        assertFalse(decision.isFallbackUsed());
        assertTrue(decision.getAppliedRules().containsAll(List.of(
                "BANK_SUPPORT", "PREFERRED_B", "SUPPORTED_A")));
        assertTrue(decision.getReason().contains("PROVIDER_B does not support bank FNB"));
    }

    private static class StaticProviderRule implements RoutingRule {
        private final String ruleId;
        private final int priority;
        private final String providerId;

        private StaticProviderRule(String ruleId, int priority, String providerId) {
            this.ruleId = ruleId;
            this.priority = priority;
            this.providerId = providerId;
        }

        @Override
        public boolean matches(Transaction transaction) {
            return true;
        }

        @Override
        public Type type() {
            return Type.PROVIDER_SELECTION;
        }

        @Override
        public String ruleId() {
            return ruleId;
        }

        @Override
        public Optional<String> providerId(Transaction transaction) {
            return Optional.of(providerId);
        }

        @Override
        public int priority() {
            return priority;
        }
    }
}
