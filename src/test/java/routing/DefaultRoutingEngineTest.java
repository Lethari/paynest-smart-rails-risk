package routing;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import config.ProviderRoutingPolicy;
import config.RoutingConfig;
import domain.Transaction;
import providers.PaymentProvider;
import providers.ProviderA;
import providers.ProviderB;
import rules.BankSupportRule;
import rules.ConfiguredProviderRule;
import rules.FallbackRule;
import rules.RoutingRule;

class DefaultRoutingEngineTest {

    @Test
    void selectsProviderAForLowAmountFnbTransaction() {
        RoutingConfig config = new RoutingConfig();
        List<PaymentProvider> providers = List.of(new ProviderA(), new ProviderB());
        DefaultRoutingEngine engine = engine(config, providers, standardRules(config));

        RouteDecision decision = engine.route(transaction("TXN-001", "500.00", "FNB"));

        assertEquals("PROVIDER_A", decision.getSelectedProvider().getProviderId());
        assertFalse(decision.isFallbackUsed());
        assertEquals(
                List.of("BANK_SUPPORT", "LOW_AMOUNT_PROVIDER_A", "PROVIDER_AVAILABILITY"),
                decision.getAppliedRules());
        assertEquals("TXN-001", decision.getTransactionReference());
    }

    @Test
    void routesAtConfiguredAmountThresholdAndImmediatelyAboveIt() {
        RoutingConfig config = new RoutingConfig();
        config.getSupportedBanks().get(RoutingConfig.PROVIDER_B).add("FNB");
        ProviderA providerA = new ProviderA();
        ProviderB providerB = new ProviderB();
        providerB.setAvailable(true);
        DefaultRoutingEngine engine = engine(
                config, List.of(providerA, providerB), standardRules(config));

        RouteDecision atThreshold = engine.route(transaction("TXN-THRESHOLD", "1000.00", "FNB"));
        RouteDecision aboveThreshold = engine.route(transaction("TXN-ABOVE", "1000.01", "FNB"));

        assertEquals("PROVIDER_A", atThreshold.getSelectedProvider().getProviderId());
        assertFalse(atThreshold.isFallbackUsed());
        assertTrue(atThreshold.getReason().contains("LOW_AMOUNT_PROVIDER_A selected"));
        assertEquals("PROVIDER_B", aboveThreshold.getSelectedProvider().getProviderId());
        assertFalse(aboveThreshold.isFallbackUsed());
        assertTrue(aboveThreshold.getReason().contains("HIGH_AMOUNT_PROVIDER_B selected"));
    }

    @Test
    void acceptsNewProviderSelectionPolicyFromConfiguration() {
        RoutingConfig config = new RoutingConfig();
        config.setProviderRoutingPolicies(List.of(new ProviderRoutingPolicy(
                "CUSTOM_AMOUNT_POLICY",
                2,
                RoutingConfig.PROVIDER_B,
                new BigDecimal("750.00"),
                true,
                null,
                false)));
        config.getSupportedBanks().get(RoutingConfig.PROVIDER_B).add("FNB");
        ProviderB providerB = new ProviderB();
        providerB.setAvailable(true);
        DefaultRoutingEngine engine = engine(
                config, List.of(new ProviderA(), providerB), standardRules(config));

        RouteDecision decision = engine.route(transaction("TXN-CUSTOM", "750.00", "FNB"));

        assertEquals("PROVIDER_B", decision.getSelectedProvider().getProviderId());
        assertFalse(decision.isFallbackUsed());
        assertTrue(decision.getReason().contains("CUSTOM_AMOUNT_POLICY selected"));
    }

    @Test
    void breaksEqualPriorityTiesAlphabeticallyByRuleId() {
        RoutingConfig config = new RoutingConfig();
        config.getSupportedBanks().get(RoutingConfig.PROVIDER_B).add("FNB");
        ProviderA providerA = new ProviderA();
        ProviderB providerB = new ProviderB();
        providerB.setAvailable(true);
        List<RoutingRule> rules = List.of(
                new BankSupportRule(1, config),
                new StaticProviderRule("Z_LAST", 2, "PROVIDER_A"),
                new StaticProviderRule("A_FIRST", 2, "PROVIDER_B"),
                new FallbackRule(99));
        DefaultRoutingEngine engine = engine(config, List.of(providerA, providerB), rules);

        RouteDecision decision = engine.route(transaction("TXN-TIE", "500.00", "FNB"));

        assertEquals("PROVIDER_B", decision.getSelectedProvider().getProviderId());
        assertFalse(decision.isFallbackUsed());
        assertTrue(decision.getReason().contains("A_FIRST selected PROVIDER_B"));
        assertEquals(
                List.of("BANK_SUPPORT", "A_FIRST", "PROVIDER_AVAILABILITY"),
                decision.getAppliedRules());
    }

    @Test
    void fallsBackWhenPreferredProviderIsUnavailable() {
        RoutingConfig config = new RoutingConfig();
        config.getSupportedBanks().get(RoutingConfig.PROVIDER_B).add("FNB");
        ProviderA providerA = new ProviderA();
        ProviderB providerB = new ProviderB();
        providerA.setAvailable(false);
        providerB.setAvailable(true);
        DefaultRoutingEngine engine = engine(
                config, List.of(providerA, providerB), standardRules(config));

        RouteDecision decision = engine.route(transaction("TXN-UNAVAILABLE", "500.00", "FNB"));

        assertEquals("PROVIDER_B", decision.getSelectedProvider().getProviderId());
        assertTrue(decision.isFallbackUsed());
        assertTrue(decision.getReason().contains("PROVIDER_A is unavailable"));
        assertEquals(List.of(
                "BANK_SUPPORT",
                "LOW_AMOUNT_PROVIDER_A",
                "PROVIDER_AVAILABILITY",
                "HIGH_AMOUNT_PROVIDER_B",
                "FALLBACK",
                "PROVIDER_AVAILABILITY"), decision.getAppliedRules());
    }

    @Test
    void refusesBankConfiguredOnlyForProviderMissingFromEngine() {
        RoutingConfig config = new RoutingConfig();
        config.getSupportedBanks().put("NOT_SUPPLIED", java.util.Set.of("NEW_BANK"));
        DefaultRoutingEngine engine = engine(
                config,
                List.of(new ProviderA(), new ProviderB()),
                standardRules(config));

        RouteDecision decision = engine.route(transaction("TXN-MISSING", "500.00", "NEW_BANK"));

        assertNull(decision.getSelectedProvider());
        assertFalse(decision.isFallbackUsed());
        assertTrue(decision.getReason().contains("Unsupported bank: NEW_BANK"));
        assertEquals(List.of("BANK_SUPPORT"), decision.getAppliedRules());
    }

    @Test
    void reportsUnsupportedBankWithoutConsideringFallback() {
        RoutingConfig config = new RoutingConfig();
        DefaultRoutingEngine engine = engine(
                config,
                List.of(new ProviderA(), new ProviderB()),
                standardRules(config));

        RouteDecision decision = engine.route(transaction("TXN-UNSUPPORTED", "500.00", "UNKNOWN"));

        assertNull(decision.getSelectedProvider());
        assertFalse(decision.isFallbackUsed());
        assertTrue(decision.getReason().contains("Unsupported bank"));
        assertEquals(List.of("BANK_SUPPORT"), decision.getAppliedRules());
    }

    @Test
    void logsTransactionReferenceWithTheDecision() {
        RoutingConfig config = new RoutingConfig();
        DefaultRoutingEngine engine = engine(
                config,
                List.of(new ProviderA(), new ProviderB()),
                standardRules(config));
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(output));
            engine.route(transaction("TXN-AUDIT", "500.00", "FNB"));
        } finally {
            System.setOut(originalOut);
        }

        assertTrue(output.toString().contains("transactionReference=TXN-AUDIT"));
    }

    @Test
    void recordsEveryProviderRuleCheckedIncludingNonmatchingRules() {
        RoutingConfig config = new RoutingConfig();
        ProviderB providerB = new ProviderB();
        providerB.setAvailable(true);
        DefaultRoutingEngine engine = engine(
                config,
                List.of(new ProviderA(), providerB),
                standardRules(config));

        RouteDecision decision = engine.route(transaction("TXN-TRACE", "500.00", "CAPITEC"));

        assertEquals("PROVIDER_B", decision.getSelectedProvider().getProviderId());
        assertTrue(decision.isFallbackUsed());
        assertEquals(List.of(
                "BANK_SUPPORT",
                "LOW_AMOUNT_PROVIDER_A",
                "HIGH_AMOUNT_PROVIDER_B",
                "FALLBACK",
                "PROVIDER_AVAILABILITY"), decision.getAppliedRules());
    }

    private static DefaultRoutingEngine engine(
            RoutingConfig config,
            List<PaymentProvider> providers,
            List<RoutingRule> rules) {
        return new DefaultRoutingEngine(rules, providers, config, new DecisionLogger());
    }

    private static List<RoutingRule> standardRules(RoutingConfig config) {
        List<RoutingRule> rules = new ArrayList<>();
        rules.add(new BankSupportRule(1, config));
        config.getProviderRoutingPolicies().stream()
                .map(ConfiguredProviderRule::new)
                .forEach(rules::add);
        rules.add(new FallbackRule(99));
        return rules;
    }

    private static Transaction transaction(String reference, String amount, String bank) {
        return new Transaction(
                reference, new BigDecimal(amount), bank, "CUST-101", Instant.now());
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
