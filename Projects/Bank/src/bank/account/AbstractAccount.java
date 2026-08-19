package bank.account;

import java.io.Serializable;

public abstract class AbstractAccount implements Account, Serializable {
    protected final String id;
    protected long amount;

    public AbstractAccount(final String id) {
        this.id = id;
        amount = 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getId() {
        return id;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public synchronized long getAmount() {
        System.out.println("Getting amount of money for bank.account " + id);
        return amount;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public synchronized void setAmount(final long amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount must be non negative.");
        }
        System.out.println("Setting " + amount + " of money for bank.account " + id);
        this.amount = amount;
    }

}
