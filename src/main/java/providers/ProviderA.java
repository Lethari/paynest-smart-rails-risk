package providers;

import domain.Transaction;

public class ProviderA extends BasePaymentProvider {

    public ProviderA() {
        super(true);// Provider A is initially available
    }

    @Override
    public boolean process(Transaction transaction) {

        if (transaction == null) {
            throw new IllegalArgumentException(
                    "Transaction cannot be null"
            );
        }

        if (!isAvailable()) {
            System.out.println("Provider A is unavailable.");
            return false;
        }

        System.out.println("Provider A processed the transaction successfully.");
        return true;
    }
}

