package service;

import java.util.Objects;

import domain.Transaction;
import payment.PaymentMethod;
import risk.RiskEvaluator;
import risk.RiskLevel;
import routing.RouteDecision;
import routing.RoutingEngine;

public class RoutedPaymentProcessor {

    private final RiskEvaluator riskEvaluator;
    private final RoutingEngine routingEngine;
    private final PaymentProcessor paymentProcessor;

    public RoutedPaymentProcessor(
            RiskEvaluator riskEvaluator,
            RoutingEngine routingEngine,
            PaymentProcessor paymentProcessor) {
        this.riskEvaluator = Objects.requireNonNull(riskEvaluator, "Risk evaluator cannot be null");
        this.routingEngine = Objects.requireNonNull(routingEngine, "Routing engine cannot be null");
        this.paymentProcessor = Objects.requireNonNull(paymentProcessor, "Payment processor cannot be null");
    }

    // Processes a payment transaction using the appropriate payment method and routing logic.
    public boolean process(Transaction transaction, PaymentMethod paymentMethod) {
        Objects.requireNonNull(transaction, "Transaction cannot be null");
        Objects.requireNonNull(paymentMethod, "Payment method cannot be null");

        if (!paymentMethod.requiresProcessorRouting()) {
            return paymentProcessor.processPayment(paymentMethod, transaction.getAmount());
        }

        RiskLevel riskLevel = riskEvaluator.evaluate(transaction);
        System.out.println("Risk level: " + riskLevel);

        if (!paymentMethod.isAvailableFor(transaction.getAmount())) {
            return paymentProcessor.processPayment(paymentMethod, transaction.getAmount());
        }

        RouteDecision decision = routingEngine.route(transaction);
        if (decision.getSelectedProvider() == null) {
            System.out.println("Payment not processed: " + decision.getReason());
            return false;
        }

        if (!decision.getSelectedProvider().process(transaction)) {
            System.out.println("Payment not processed by " + decision.getSelectedProvider().getProviderId());
            return false;
        }

        return paymentProcessor.processPayment(paymentMethod, transaction.getAmount());
    }
}
