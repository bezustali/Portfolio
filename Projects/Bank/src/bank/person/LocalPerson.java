package bank.person;

import bank.account.Account;
import bank.account.LocalAccount;

import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

public class LocalPerson extends AbstractPerson {
    private final ConcurrentMap<String, Account> accounts;

    public LocalPerson(final String name, final String surname, final String passport, final ConcurrentMap<String, Account> accounts) {
        super(name, surname, passport);
        this.accounts = accounts;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Account getAccount(final String subId) {
        return accounts.get(subId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Account createAccount(final String subId) {
        final Account newAccount = new LocalAccount(getFullAccountId(subId));
        final Account existing = accounts.putIfAbsent(subId, newAccount);
        return Objects.requireNonNullElse(existing, newAccount);
    }
}
