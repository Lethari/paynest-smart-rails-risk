package domain;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class TransactionTest {

        // Test that the Transaction constructor rejects null and non-positive amounts
        @Test
        void rejectsNullAndNonPositiveAmounts() {
                Instant timestamp = Instant.parse("2026-12-03T12:00:00Z");
                
                assertThrows(IllegalArgumentException.class, () -> new Transaction(
                        "TXN-NULL-AMOUNT", null, "FNB", "CUST-1", timestamp));

                assertThrows(IllegalArgumentException.class, () -> new Transaction(
                        "TXN-ZERO-AMOUNT", BigDecimal.ZERO, "FNB", "CUST-1", timestamp));

                assertThrows(IllegalArgumentException.class, () -> new Transaction(
                        "TXN-NEGATIVE-AMOUNT", new BigDecimal("-0.01"), "FNB", "CUST-1", timestamp));
        }
}
