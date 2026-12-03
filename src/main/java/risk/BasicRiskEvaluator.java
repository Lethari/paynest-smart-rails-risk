package risk;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

import config.RiskConfig;
import domain.Transaction;
import history.TransactionHistoryProvider;


public class BasicRiskEvaluator implements RiskEvaluator {

    private static final BigDecimal LOW_RISK_LIMIT = new BigDecimal("1000.00");
    private static final BigDecimal MEDIUM_RISK_LIMIT = new BigDecimal("10000.00");

    private static final int TRANSACTION_LIMIT = 3;
    private static final Duration TIME_WINDOW = Duration.ofMinutes(2);

    private final TransactionHistoryProvider historyProvider;
    private final RiskConfig riskConfig;

    public BasicRiskEvaluator(TransactionHistoryProvider historyProvider, RiskConfig riskConfig) {
            this.historyProvider = historyProvider;
            this.riskConfig = riskConfig;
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

        if (amount.compareTo(MEDIUM_RISK_LIMIT) > 0) {
        riskLevel = RiskLevel.HIGH;
    } else if (amount.compareTo(LOW_RISK_LIMIT) > 0) {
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