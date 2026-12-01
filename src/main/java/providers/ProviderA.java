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
            System.out.println("Provider_A is unavailable.");
            return false;
        }

        System.out.println("Provider_A processed the transaction successfully.");
        return true;
    }

    @Override
    public String getProviderId() {
        return "PROVIDER_A";
    }
}

