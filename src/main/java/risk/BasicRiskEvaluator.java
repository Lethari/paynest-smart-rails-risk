package risk;

import domain.Transaction;

/**
 * Minimal risk evaluator (Capstone 3 — students add rules and scoring).
 */
public class BasicRiskEvaluator implements RiskEvaluator {

    @Override
    public RiskLevel evaluate(Object transactionObject) {
        Transaction transaction = (Transaction) transactionObject;
        if (transaction == null) {
            return RiskLevel.LOW;
        }
        // TODO: Evaluate based on transaction amount
        // TODO: Consider transaction frequency (requires history / session — design it)
        return RiskLevel.LOW;
    }
}