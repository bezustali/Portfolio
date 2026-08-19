package bank;

import bank.account.Account;
import bank.exception.BankException;
import bank.person.Person;
import bank.person.PersonType;

import java.net.MalformedURLException;
import java.rmi.Naming;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;

public final class Client {
    /**
     * Utility class.
     */
    private Client() {
    }

    /**
     * Entry point for the bank.Bank bank.Client application.
     * <p>
     * The application accepts five command-line arguments:
     * name, surname, passport number, bank.account identifier, and the amount to change.
     * <p>
     * <b>Workflow:</b>
     * <ol>
     *     <li>Connects to the remote bank server using RMI.</li>
     *     <li>Retrieves a remote bank.person by passport. If the bank.person is missing, a new one is created.
     *         Otherwise, the provided name and surname are verified against existing records.</li>
     *     <li>Retrieves the specified bank.account for the bank.person. If the bank.account does not exist,
     *         it is created with a zero balance.</li>
     *     <li>Updates the bank.account balance by the specified amount and prints the result to the console.</li>
     *     <li>Demonstrates the difference between <b>REMOTE</b> and <b>LOCAL</b> bank.person types by
     *         modifying a local snapshot and verifying that the server remains unaffected.</li>
     * </ol>
     *
     * @param args command-line arguments: {@code <name> <surname> <passport> <bank.account-id> <amount-change>}
     * @throws RemoteException if a communication error occurs with the remote bank server.
     */
    public static void main(final String[] args) throws RemoteException, BankException {

        System.out.println("bank.Client starting...");
        if (args.length != 5) {
            System.out.println("Usage: bank.Client <name> <surname> <passport> <bank.account id> <amount change>");
            return;
        }

        final String name = args[0];
        final String surname = args[1];
        final String passport = args[2];
        final String subId = args[3];
        final int amountChange;

        try {
            amountChange = Integer.parseInt(args[4]);
        } catch (final NumberFormatException e) {
            System.out.println("Amount change must be an integer");
            return;
        }

        final Bank bank;
        try {
            bank = (Bank) Naming.lookup("//localhost/bank");
        } catch (final NotBoundException e) {
            System.out.println("bank.Bank is not bound");
            return;
        } catch (final MalformedURLException e) {
            System.out.println("bank.Bank URL is invalid");
            return;
        }

        Person person = bank.getPerson(passport, PersonType.REMOTE);
        if (person == null) {
            System.out.println("Person not found. Creating new bank.person.");
            person = bank.createPerson(name, surname, passport);
        } else {
            System.out.println("Person found. Verifying data.");
            if (!person.getName().equals(name) || !person.getSurname().equals(surname)) {
                System.out.println("Error: Provided name or surname does not match existing records.");
                return;
            }
        }

        Account account = person.getAccount(subId);
        if (account == null) {
            System.out.println("Account not found. Creating bank.account.");
            account = bank.createAccount(passport, subId);
        } else {
            System.out.println("Account already exists.");
        }

        System.out.println("Account id: " + account.getId());
        System.out.println("Current balance: " + account.getAmount());
        System.out.println("Applying change: " + amountChange);

        try {
            account.setAmount(account.getAmount() + amountChange);
            System.out.println("New balance: " + account.getAmount());
        } catch (final IllegalArgumentException e) {
            System.out.println("Failed to update amount: " + e.getMessage());
        }

        final Person localPerson = bank.getPerson(passport, PersonType.LOCAL);
        final Account localAccount = localPerson.getAccount(subId);

        System.out.println("Local balance (before): " + localAccount.getAmount());
        System.out.println("Adding 500 to LOCAL bank.account...");
        localAccount.setAmount(localAccount.getAmount() + 500);
        System.out.println("Local balance (after): " + localAccount.getAmount());

        final Account remoteAccountAgain = bank.getPerson(passport, PersonType.REMOTE).getAccount(subId);
        System.out.println("Remote balance on server: " + remoteAccountAgain.getAmount());
    }
}
