package risk;

/**
 * Evaluates risk for a transaction (Capstone 3 — students implement scoring).
 */
public interface RiskEvaluator {

    /**
     * Evaluates the risk of a transaction.
     *
     * @param transactionObject the transaction to evaluate (as Object for flexibility)
     * @return the risk level of the transaction
     */
    RiskLevel evaluate(Object transactionObject);
}
