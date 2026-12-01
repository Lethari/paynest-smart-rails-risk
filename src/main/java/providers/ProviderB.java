package providers;

import domain.Transaction;


public class ProviderB extends BasePaymentProvider {

    public ProviderB() {
        super(false); // Provider B is initially unavailable
    }

    @Override
    public boolean process(Transaction transaction) {
        if (transaction == null) {
            throw new IllegalArgumentException("Transaction cannot be null");
        }

        if (!isAvailable()) {
            System.out.println("Provider_B is unavailable.");
            return false;
        }

        System.out.println("Provider_B processed the transaction successfully.");
        return true;
    }

    @Override
    public String getProviderId() {
        return "PROVIDER_B";
    }
}