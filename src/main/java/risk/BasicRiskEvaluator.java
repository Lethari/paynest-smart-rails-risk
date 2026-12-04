package risk;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

import config.RiskConfig;
import domain.Transaction;
import history.TransactionHistoryProvider;


public class BasicRiskEvaluator implements RiskEvaluator {

    private final TransactionHistoryProvider historyProvider;
    private final RiskConfig riskConfig;

    public BasicRiskEvaluator(TransactionHistoryProvider historyProvider, RiskConfig riskConfig) {
        this.historyProvider = Objects.requireNonNull(historyProvider, "Transaction history cannot be null");
        this.riskConfig = Objects.requireNonNull(riskConfig, "Risk config cannot be null");
    }

    private boolean hasHighTransactionFrequency(Transaction transaction) {

    Instant windowStart = transaction.getTimestamp()
                    .minus(riskConfig.getTimeWindow());

    List<Transaction> recentTransactions =
            historyProvider.findRecentTransactions(
                    transaction.getCustomerId(),
                    windowStart,
                    transaction.getTimestamp()
            );

    return recentTransactions.size() >= riskConfig.getTransactionLimit() -1;
}

@Override
        public RiskLevel evaluate(Object transactionObject) {
            
            if (!(transactionObject instanceof Transaction transaction)) {
                throw new IllegalArgumentException("A valid transaction is required.");
            }
        
        // Check previous transactions before recording the current one
        boolean highFrequency = hasHighTransactionFrequency(transaction);

        // Determine risk based on transaction amount
        BigDecimal amount = transaction.getAmount();

        RiskLevel riskLevel;

        if (amount.compareTo(riskConfig.getMediumRiskLimit()) > 0) {
            riskLevel = RiskLevel.HIGH;
        } else if (amount.compareTo(riskConfig.getLowRiskLimit()) > 0) {
            riskLevel = RiskLevel.MEDIUM;
        } else {
            riskLevel = RiskLevel.LOW;
        }

    // High transaction frequency increases risk to HIGH
    if (highFrequency) {
        riskLevel = RiskLevel.HIGH;
    }

    // Record current transaction after evaluating its history
    historyProvider.addTransaction(transaction);

    return riskLevel;
}

}