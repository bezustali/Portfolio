package bank;

import bank.account.Account;
import bank.account.LocalAccount;
import bank.account.RemoteAccount;
import bank.exception.BankException;
import bank.person.LocalPerson;
import bank.person.Person;
import bank.person.PersonType;
import bank.person.RemotePerson;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public class RemoteBank implements Bank {
    private final int port;
    private final ConcurrentMap<String, Account> accountById = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, Person> personByPassport = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, List<Account>> accountsByPassport = new ConcurrentHashMap<>();

    public RemoteBank(final int port) {
        this.port = port;
    }

    @Override
    public Account createAccount(final String passport, final String subId) throws RemoteException, BankException {
        final List<Account> accounts = accountsByPassport.get(passport);

        if (accounts == null) {
            throw new BankException("Person with passport <" + passport + "> was not found");
        }

        final String id = passport + ":" + subId;
        return create(
                new RemoteAccount(id),
                id,
                accountById,
                "account " + id,
                accounts::add
        );
    }

    @Override
    public Account getAccount(final String id) {
        System.out.println("Retrieving bank.account " + id);
        return accountById.get(id);
    }

    @Override
    public Person createPerson(final String name, final String surname, final String passport) throws RemoteException, BankException {
        final Person created = create(
                new RemotePerson(name, surname, passport, this),
                passport,
                personByPassport,
                "person " + name + " " + surname + " " + passport + ".",
                person -> accountsByPassport.put(passport, new CopyOnWriteArrayList<>())
        );
        if (!created.getName().equals(name)) {
            throw new BankException("Person with passport <" + passport + "> exist with different name");
        }
        if (!created.getSurname().equals(surname)) {
            throw new BankException("Person with passport <" + passport + "> exist with different name");
        }
        return created;
    }

    @Override
    public Person getPerson(final String passport, final PersonType type) throws RemoteException {
        return switch (type) {
            case REMOTE -> getRemotePerson(passport);
            case LOCAL -> getLocalPerson(passport);
        };
    }

    private Person getRemotePerson(final String passport) {
        return personByPassport.get(passport);
    }

    private Person getLocalPerson(final String passport) throws RemoteException {
        final Person person = personByPassport.get(passport);
        if (person == null) {
            return null;
        }

        final List<Account> accounts = accountsByPassport.get(passport);
        final ConcurrentMap<String, Account> personAccounts = new ConcurrentHashMap<>();
        final int startSubId = passport.length() + 1;

        for (final Account account : accounts) {
            synchronized (account) {
                final String accountId = account.getId();
                final String subId = accountId.substring(startSubId);
                personAccounts.put(subId, new LocalAccount(accountId, account.getAmount()));
            }
        }

        return new LocalPerson(person.getName(), person.getSurname(), person.getPassport(), personAccounts);
    }

    private <E extends Remote> E create(final E entity,
                                        final String key,
                                        final ConcurrentMap<String, E> map,
                                        final String message,
                                        final Consumer<E> consumer) throws RemoteException {
        System.out.println("Creating " + message);
        final E existing = map.putIfAbsent(key, entity);
        if (existing == null) {
            UnicastRemoteObject.exportObject(entity, port);
            consumer.accept(entity);
            return entity;
        } else {
            return existing;
        }
    }
}
