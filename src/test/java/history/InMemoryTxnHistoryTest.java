package history;

import domain.Transaction;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;


public class InMemoryTxnHistoryTest {
    @Test
    void shouldReturnTransactionsForSpecifiedCustomer() {
        InMemoryTxnHistory history = new InMemoryTxnHistory();
        Instant now = Instant.parse("2026-12-03T10:00:00Z");

        Transaction first = new Transaction(
            "TXN-001", new BigDecimal("500.00"), "FNB", "CUST-101", now);
        
        Transaction second = new Transaction(
            "TXN-002", new BigDecimal("500.00"), "ABSA", "CUST-202", now);

        history.addTransaction(first);
        history.addTransaction(second);

            List<Transaction> results = history.findRecentTransactions(
                "CUST-101", now.minusSeconds(120), now);

        assertEquals(1, results.size());
        assertEquals("CUST-101", results.get(0).getCustomerId());
    }

    @Test
    void shouldExcludeTransactionsOutsideTimeWindow() {
        InMemoryTxnHistory history = new InMemoryTxnHistory();
        Instant now = Instant.parse("2026-12-03T10:00:00Z");

        Transaction oldTransaction = new Transaction(
            "TXN-003", new BigDecimal("500.00"), "FNB", "CUST-101", now.minusSeconds(300));

        history.addTransaction(oldTransaction);

            List<Transaction> results = history.findRecentTransactions(
                "CUST-101", now.minusSeconds(120), now);

        assertTrue(results.isEmpty());
    }

    @Test
    void shouldReturnTransactionsWithinTimeWindow() {
        InMemoryTxnHistory history = new InMemoryTxnHistory();
        Instant now = Instant.parse("2026-12-03T10:00:00Z");

        Transaction recentTransaction = new Transaction(
            "TXN-004", new BigDecimal("800.00"), "FNB", "CUST-101", now.minusSeconds(60));

        history.addTransaction(recentTransaction);

            List<Transaction> results = history.findRecentTransactions(
                "CUST-101", now.minusSeconds(120), now);

        assertEquals(1, results.size());
    }
}
