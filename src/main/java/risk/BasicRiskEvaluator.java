package risk;

import java.math.BigDecimal;

import domain.Transaction;


public class BasicRiskEvaluator implements RiskEvaluator {

    private static final BigDecimal LOW_RISK_LIMIT = new BigDecimal("1000.00");
    private static final BigDecimal MEDIUM_RISK_LIMIT = new BigDecimal("10000.00");

    @Override
    public RiskLevel evaluate(Object transactionObject) {

        if(!(transactionObject instanceof Transaction transaction)) {
            throw new IllegalArgumentException("A valid transaction is required.");
        }

        BigDecimal amount = transaction.getAmount();
        if(amount.compareTo(MEDIUM_RISK_LIMIT) > 0) {
            return RiskLevel.HIGH;
        }

        if(amount.compareTo(LOW_RISK_LIMIT) > 0) {
            return RiskLevel.MEDIUM;
        }

        return RiskLevel.LOW;
    }
}