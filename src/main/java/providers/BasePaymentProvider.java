package providers;

import domain.Transaction;

//Base class for payment providers.
public abstract class BasePaymentProvider implements PaymentProvider {
    private boolean available;

    protected BasePaymentProvider(boolean available) {
        this.available = available;
    }

    @Override
    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public abstract boolean process(Transaction transaction);

}
