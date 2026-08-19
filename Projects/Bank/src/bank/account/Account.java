package bank.account;

import java.rmi.*;

public interface Account extends Remote {
    /** Returns bank.account identifier. */
    String getId() throws RemoteException;

    /** Returns amount of money in the bank.account. */
    long getAmount() throws RemoteException;

    /** Sets amount of money in the bank.account. */
    void setAmount(long amount) throws RemoteException;
}
