package bank.account;

import java.io.Serializable;

public class LocalAccount extends AbstractAccount implements Serializable {

    public LocalAccount(final String id) {
        super(id);
    }

    public LocalAccount(final String id, final long amount) {
        super(id);
        this.amount = amount;
    }
}
