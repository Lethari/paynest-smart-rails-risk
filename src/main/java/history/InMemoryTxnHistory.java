package history;

import domain.Transaction;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class InMemoryTxnHistory implements TransactionHistoryProvider {

        private final List<Transaction> transactions = new ArrayList<>();

        public void addTransaction(Transaction transaction) {
                if (transaction == null) {
                throw new IllegalArgumentException("Transaction cannot be null.");
        }

        transactions.add(transaction);
}

        @Override
        public List<Transaction> findRecentTransactions(
                String customerId,
                Instant from,
                Instant to
        ) {
        return transactions.stream()
                .filter(transaction ->
                        transaction.getCustomerId().equals(customerId))
                .filter(transaction ->
                        !transaction.getTimestamp().isBefore(from))
                .filter(transaction ->
                        !transaction.getTimestamp().isAfter(to))
                .toList();
        }
}
