package history;

import domain.Transaction;

import java.time.Instant;
import java.util.List;

public interface TransactionHistoryProvider {
    
    List<Transaction>findRecentTransactions(
        String customerId,
        Instant from,
        Instant to
    );
    
    void addTransaction(Transaction transaction);
}
