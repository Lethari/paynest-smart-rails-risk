package risk;

import domain.Transaction;

// Interface for evaluating the risk of a transaction
public interface RiskEvaluator {

    /**
     * Evaluates the risk of a transaction.
     *
     * @param transaction the transaction to evaluate
     * @return the risk level of the transaction
     */
    RiskLevel evaluate(Transaction transaction);
}
