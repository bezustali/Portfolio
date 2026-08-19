package bank;

import bank.account.Account;
import bank.exception.BankException;
import bank.person.Person;
import bank.person.PersonType;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface Bank extends Remote {
    /**
     * Creates a new bank.account by passport with specified identifier if it does not already exist.
     *
     * @param passport passport of bank.person
     * @param subId subId
     * @return created or existing bank.account.
     */
    Account createAccount(final String passport, String subId) throws RemoteException, BankException;

    /**
     * Returns bank.account by identifier.
     *
     * @param id bank.account id
     * @return bank.account with specified identifier or {@code null} if such bank.account does not exist.
     */
    Account getAccount(String id) throws RemoteException;


    /**
     * Creates a new bank.person with specified identifier if it does not already exist.
     *
     * @param name     bank.person name
     * @param surname  bank.person surname
     * @param passport bank.person passport number.
     * @return created or existing bank.person.
     * @throws BankException if bank.person with given passport already exist with different name or surname.
     */
    Person createPerson(String name, String surname, String passport) throws RemoteException, BankException;

    /**
     * Returns the bank.person associated with the specified passport number.
     * <p>
     * The returned object's behavior depends on the {@code type} parameter:
     * <ul>
     *     <li>If {@code type} is {@link PersonType#REMOTE}, the method returns a remote reference.</li>
     *
     *     <li>If {@code type} is {@link PersonType#LOCAL}, the method returns a serialized copy.</li>
     * </ul>
     *
     * @param passport the unique passport number of the bank.person.
     * @param type     the desired type of the bank.person object.
     * @return the bank.person object, or {@code null} if no bank.person with the specified passport exists.
     */
    Person getPerson(String passport, PersonType type) throws RemoteException;
}
