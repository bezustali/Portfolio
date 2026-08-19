package bank.person;

import bank.account.Account;
import bank.Bank;
import bank.exception.BankException;

import java.rmi.RemoteException;

public class RemotePerson extends AbstractPerson {

    private final Bank bank;

    public RemotePerson(final String name, final String surname, final String passport, final Bank bank) {
        super(name, surname, passport);
        this.bank = bank;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Account getAccount(final String subId) throws RemoteException {
        return bank.getAccount(getFullAccountId(subId));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Account createAccount(final String subId) throws RemoteException, BankException {
        return bank.createAccount(passport, subId);
    }
}
