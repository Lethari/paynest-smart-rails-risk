package routing;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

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
    }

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
}
