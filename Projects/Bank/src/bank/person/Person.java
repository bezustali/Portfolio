package bank.person;

import bank.account.Account;
import bank.exception.BankException;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface Person extends Remote {
    /**
     * Returns bank.person's name.
     */
    String getName() throws RemoteException;

    /**
     * Returns bank.person's surname.
     */
    String getSurname() throws RemoteException;


    /**
     * Returns bank.person's passport.
     */
    String getPassport() throws RemoteException;

    /**
     * Returns the bank bank.account associated with this bank.person and the specified sub-identifier.
     * The full bank.account identifier is expected to be in the format {@code passport:subId}.
     *
     * @param subId the sub-identifier of the bank.account.
     * @return the bank.account with the constructed identifier, or {@code null} if it does not exist.
     */
    Account getAccount(String subId) throws RemoteException;

    /**
     * Creates a new bank bank.account for this bank.person with the specified sub-identifier, if it does not already exist.
     * The new bank.account will have a full identifier in the format {@code passport:subId}.
     *
     * @param subId the sub-identifier for the new bank.account.
     * @return the newly created bank.account or an existing one if it already exists.
     */
    Account createAccount(String subId) throws RemoteException, BankException;
}
