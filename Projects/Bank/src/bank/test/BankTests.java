package bank.test;

import bank.account.Account;
import bank.exception.BankException;
import bank.person.Person;
import bank.person.PersonType;
import org.junit.jupiter.api.Test;
import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static java.lang.Thread.sleep;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

public class BankTests extends BaseBankTest {
    protected static final int MAX_THREADS = 10;
    private static final List<String> FIRST_NAMES = List.of("Тимур", "Георгий", "Штефан", "Иван", "Айгина", "Мурад", "Максим", "Лидия", "Владимир", "Леонид", "Никита", "Виктория", "Егор", "Ульяна", "Дмитрий", "Андрей", "Владислав", "Михаил", "Диана", "Вячеслав", "Артём", "Кристиан", "Константин", "Давид", "Вероника", "Федор", "Марк", "Александр", "Святослав", "Антон", "Арсений", "Николай", "Самир", "Азамат", "Таисия", "Лейла", "Богдан", "Валентин", "Ярослав", "Роман", "Кирилл", "Даниил", "Екатерина", "Виктор", "Тарас", "Фарук", "Кристина", "Сергей", "Алексей", "Фёдор", "Платон", "Валерий", "Милена", "Илья", "Степан", "Софья", "Виталий", "Абдурахман", "Дениз", "Руслан", "Денис", "Арина", "Полина", "Артур", "Ренат", "Анастасия", "Анна", "Тимофей", "Любовь", "Семён", "Артем", "Яна", "Мария", "Тамара", "Алиса", "Родион", "Прохор", "Олег", "Вера", "Маргарита", "Мариана", "Ахмед", "Ирада", "Глеб", "Аким", "Вадим", "Нир", "Юрий", "Дарья", "Эрнест");
    private static final List<String> LAST_NAMES = List.of("Аверин", "Акопян", "Албу", "Алешин", "Алимова", "Алиханов", "Андрианов", "Аникина", "Антимиров", "Антонов", "Арович", "Арсеньева", "Артемов", "Афанасьева", "Ахметзянов", "Бабенко", "Бакрадзе", "Балашев", "Белов", "Белогурова", "Бирин", "Бобков", "Богдан", "Болотнюк", "Бросленко", "Буланова", "Бурлаков", "Буровин", "Быргазов", "Васильев", "Вахов", "Вдовин", "Веретенов", "Владимиренко", "Вологдин", "Галиуллин", "Гарафутдинов", "Гатов", "Герасимова", "Гильманова", "Гладилин", "Глазков", "Гобов", "Голубев", "Горюнов", "Григорьев", "Грицюк", "Гришаненко", "Губарева", "Давтян", "Давыденко", "Дворецкий", "Дегтярев", "Денисов", "Джафаров", "Дигин", "Долгачев", "Дорин", "Дорофеев", "Дорохова", "Ежов", "Екимов", "Елисеев", "Ерещенко", "Ерин", "Ерманов", "Ермоленко", "Жуков", "Залесский", "Захаров", "Иванов", "Иванычев", "Израйлев", "Калиновский", "Карсаков", "Ким", "Клосинский", "Ковалев", "Кожухарь", "Колесников", "Колинько", "Колодников", "Колоколов", "Кольев", "Корюкин", "Косенков", "Костин", "Кочетов", "Кузнецов", "Кузьменко", "Кулешов", "Кулиш", "Куприянов", "Лапин", "Лебедев", "Леднев", "Лепинских", "Лобышев", "Лукова", "Луцкий", "Магомедов", "Мажоров", "Максимов", "Малых", "Мамлеев", "Мамонтов", "Матурин", "Мигали", "Микелов", "Мирзазянов", "Миронова", "Митин", "Михайлов", "Мишанин", "Молоствов", "Морозов", "Морозова", "Мошников", "Мулюков", "Мурзов", "Низамов", "Никитенкова", "Никитин", "Новиков", "Новожилов", "Нуртдинов", "Огиенко", "Орешина", "Орлов", "Орлова", "Палатин", "Панькина", "Пармон", "Паршенцев", "Пахомов", "Пашков", "Петров", "Повышев", "Порфирьева", "Потапов", "Профе", "Прохоренков", "Прялкова", "Пугаев", "Пучков", "Редькин", "Родина", "Родичев", "Романова", "Руденко", "Свистунова", "Селетков", "Селин", "Семенов", "Семенюк", "Сергеев", "Синицына", "Ситников", "Смирнов", "Соловьёва", "Сотникова", "Стальмахова", "Старков", "Стафеев", "Степаненко", "Стрелкин", "Суфияров", "Сущенков", "Таратушкин", "Тенекеджи", "Тетушкин", "Тохов", "Успенский", "Фазылова", "Федоров", "Фёдорова", "Хам", "Холодкова", "Худалла", "Цимбалист", "Черепанов", "Черкасов", "Чернобай", "Чернов", "Чукавин", "Чухин", "Шаповалов", "Швец", "Шемидько", "Штейнберг", "Шумовский", "Шундеева", "Щипунова", "Эльбонов", "Юдина", "Юрийчак", "Яковлев", "Якубовский", "Якуничева");
    public static final String NON_EXIST = "non_exist";

    @Test
    public void test01_createRemotePerson() throws RemoteException, BankException {
        final String name = getRandomFirstName();
        final String surname = getRandomLastName();
        final String passport = getRandomLongAsString();

        final Person person = bank.createPerson(name, surname, passport);

        checkPerson(person, name, surname, passport);

        final Person remotePerson = getRemotePerson(passport);
        checkPerson(remotePerson, name, surname, passport);

        final String accountSubId = getRandomLongAsString();
        final Account account = bank.createAccount(passport, accountSubId);
        final int amount = 100;
        account.setAmount(amount);

        assertEquals(amount, getAmount(remotePerson, accountSubId));
    }

    @Test
    public void test02_createLocalPerson() throws RemoteException, BankException {
        final String name = getRandomFirstName();
        final String surname = getRandomLastName();
        final String passport = getRandomLongAsString();

        final Person person = bank.createPerson(name, surname, passport);

        checkPerson(person, name, surname, passport);

        final String accountSubId = getRandomLongAsString();
        final Account account = bank.createAccount(passport, accountSubId);
        final int oldAmount = 100;
        final int newAmount = 1000;

        account.setAmount(oldAmount);

        final Person localPerson = getLocalPerson(passport);

        checkPerson(localPerson, name, surname, passport);
        account.setAmount(newAmount);

        assertEquals(oldAmount, getAmount(localPerson, accountSubId));
        assertEquals(newAmount, getAmount(person, accountSubId));
    }

    @Test
    public void test03_createAccountForNonExistingPerson() {
        assertThrows(BankException.class, () -> bank.createAccount(NON_EXIST, NON_EXIST));
    }

    @Test
    public void test04_remoteAccountGlobalChanges() throws RemoteException, BankException {
        final String passport = createRandomPerson().getPassport();
        final String subId = getRandomLongAsString();
        final int amount = 100;

        runParallel(MAX_THREADS, (i) -> {
            final Person p = getRemotePerson(passport);
            final Account acc = p.createAccount(subId + i);
            acc.setAmount(amount);
        });

        long total = 0;
        for (int i = 0; i < MAX_THREADS; i++) {
            final Account account = bank.getAccount(passport + ":" + subId + i);
            total += account.getAmount();
        }
        assertEquals(amount * MAX_THREADS, total);
    }

    @Test
    public void test05_negativeBalanceRejection() throws RemoteException, BankException {
        final String passport = createRandomPerson().getPassport();
        final Account account = bank.createAccount(passport, getRandomLongAsString());

        final int amount = 100;
        account.setAmount(amount);
        assertThrows(IllegalArgumentException.class, () -> account.setAmount(-amount));
        assertEquals(amount, account.getAmount());
    }

    @Test
    public void test06_localPersonSnapshot() throws RemoteException, BankException {
        final String passport = createRandomPerson().getPassport();
        final String subId = getRandomLongAsString();

        final Account remoteAccount = bank.createAccount(passport, subId);
        final int oldAmount = 100;
        final int newAmount = 1;
        remoteAccount.setAmount(oldAmount);

        final Person localPerson = getLocalPerson(passport);

        remoteAccount.setAmount(newAmount);
        assertEquals(newAmount, remoteAccount.getAmount());

        final Account localAccount = localPerson.getAccount(subId);
        assertEquals(oldAmount, localAccount.getAmount());
    }

    @Test
    public void test07_parallelLocalPerson() throws RemoteException, BankException {
        final String passport = createRandomPerson().getPassport();
        final String subId = getRandomLongAsString();

        final int numAccounts = 5;
        final List<Account> accounts = new ArrayList<>();
        for (int i = 0; i < numAccounts; i++) {
            accounts.add(bank.createAccount(passport, subId + i));
        }

        runParallel(MAX_THREADS, (threadIndex) -> {
            if (threadIndex == 0) {
                for (int i = 0; i < 1000; i++) {
                    final Person localPerson = getLocalPerson(passport);
                    assertNotNull(localPerson);

                    for (int j = 0; j < numAccounts; j++) {
                        final Account localAcc = localPerson.getAccount(subId + j);
                        assertNotNull(localAcc);
                        assertTrue(localAcc.getAmount() >= 0);
                    }
                }
            } else {
                for (int i = 0; i < 1000; i++) {
                    final Account acc = accounts.get(RANDOM.nextInt(numAccounts));
                    acc.setAmount(RANDOM.nextLong(1000));
                }
            }
        });

    }

    @Test
    public void test08_parallelAccountCreation() throws RemoteException, BankException {
        final String passport = createRandomPerson().getPassport();

        final List<String> createdAccountSubIds = new CopyOnWriteArrayList<>();

        runParallel(MAX_THREADS, (threadIndex) -> {
            Thread.sleep(RANDOM.nextInt(50));
            if (threadIndex % 2 == 0) {
                for (int i = 0; i < 100; i++) {
                    final List<String> expectedSubIds = new ArrayList<>(createdAccountSubIds);
                    final Person localPerson = getLocalPerson(passport);
                    assertNotNull(localPerson);
                    for (final String subId : expectedSubIds) {
                        final Account localAccount = localPerson.getAccount(subId);
                        assertNotNull(localAccount);
                    }
                }
            } else {
                for (int i = 0; i < 100; i++) {
                    final String subId = getRandomLongAsString();
                    bank.createAccount(passport, subId);
                    createdAccountSubIds.add(subId);
                }
            }
        });

        final Person finalLocalPerson = getLocalPerson(passport);
        for (final String subId : createdAccountSubIds) {
            assertNotNull(finalLocalPerson.getAccount(subId));
        }
    }

    @Test
    public void test09_twoPersons() throws RemoteException, BankException {
        final String passport1 = getRandomLongAsString();
        final String passport2 = getRandomLongAsString();

        final Person person1 = bank.createPerson(getRandomFirstName(), getRandomLastName(), passport1);
        final Person person2 = bank.createPerson(getRandomFirstName(), getRandomLastName(), passport2);

        final String subId = getRandomLongAsString();

        final Account account1 = bank.createAccount(passport1, subId);
        final Account account2 = bank.createAccount(passport2, subId);

        final int amount1 = 100;
        account1.setAmount(amount1);

        final int amount2 = 500;
        account2.setAmount(amount2);

        assertEquals(amount1, getAmount(person1, subId));
        assertEquals(amount2, getAmount(person2, subId));

        final Person local1 = getLocalPerson(passport1);
        final Person local2 = getLocalPerson(passport2);

        assertEquals(amount1, getAmount(local1, subId));
        assertEquals(amount2, getAmount(local2, subId));

        assertNull(person1.getAccount(NON_EXIST));
    }

    @Test
    public void test10_parallelSamePerson() throws RemoteException {
        final String name = getRandomFirstName();
        final String surname = getRandomLastName();
        final String passport = getRandomLongAsString();

        final List<Person> createdPersons = new CopyOnWriteArrayList<>();

        runParallel(MAX_THREADS, (_) -> {
            final Person person = bank.createPerson(name, surname, passport);
            createdPersons.add(person);
        });

        assertEquals(MAX_THREADS, createdPersons.size());

        final Person referencePerson = createdPersons.getFirst();
        checkPerson(referencePerson, name, surname, passport);

        createdPersons.forEach(p ->
                assertDoesNotThrow(() -> checkPerson(p, name, surname, passport))
        );

        final Person remotePerson = getRemotePerson(passport);
        assertNotNull(remotePerson);
    }

    @Test
    public void test11_createExistingPerson() throws RemoteException, BankException {
        final String originalName = "Ivan";
        final String originalSurname = "Pakhovskii";
        final String passport = getRandomLongAsString();
        bank.createPerson(originalName, originalSurname, passport);

        assertThrows(BankException.class, () -> bank.createPerson("Georgy", originalSurname, passport));

        assertThrows(BankException.class, () -> bank.createPerson(originalName, "Korneev", passport));

        assertDoesNotThrow(() -> bank.createPerson(originalName, originalSurname, passport));
    }

    @Test
    public void test12_accountIdFormatCheck() throws RemoteException, BankException {
        final String passport = createRandomPerson().getPassport();
        final String subId = getRandomLongAsString();
        final String expectedId = passport + ":" + subId;

        final Account account = bank.createAccount(passport, subId);
        assertEquals(expectedId, account.getId());

        final Person localPerson = getLocalPerson(passport);
        final Account localAccount = localPerson.getAccount(subId);
        assertEquals(expectedId, localAccount.getId());
    }

    @Test
    public void test13_createExistingAccount() throws RemoteException, BankException {
        final String passport = createRandomPerson().getPassport();
        final String subId = getRandomLongAsString();

        final Account account1 = bank.createAccount(passport, subId);
        final int amount = 100;
        account1.setAmount(amount);

        final Account account2 = bank.createAccount(passport, subId);
        assertEquals(amount, account2.getAmount());
    }

    @Test
    public void test14_multipleLocalPersons() throws RemoteException, BankException {
        final String passport = createRandomPerson().getPassport();
        final String subId = getRandomLongAsString();

        final int oldAmount = 100;
        final int newAmount = 1;

        bank.createAccount(passport, subId).setAmount(oldAmount);

        final Person localPerson1 = getLocalPerson(passport);
        final Person localPerson2 = getLocalPerson(passport);
        final Person remotePerson = getRemotePerson(passport);

        localPerson1.getAccount(subId).setAmount(newAmount);

        assertEquals(newAmount, getAmount(localPerson1, subId));
        assertEquals(oldAmount, getAmount(localPerson2, subId));
        assertEquals(oldAmount, getAmount(remotePerson, subId));
        assertEquals(oldAmount, bank.getAccount(passport + ":" + subId).getAmount());
    }

    @Test
    public void test15_multipleRemotePersons() throws RemoteException, BankException {
        final String passport = createRandomPerson().getPassport();
        final String subId = getRandomLongAsString();

        final int oldAmount = 100;
        final int newAmount = 1;

        bank.createAccount(passport, subId).setAmount(oldAmount);

        final Person remotePerson1 = getRemotePerson(passport);
        final Person remotePerson2 = getRemotePerson(passport);
        final Person localPerson = getLocalPerson(passport);

        remotePerson1.getAccount(subId).setAmount(newAmount);

        assertEquals(newAmount, getAmount(remotePerson1, subId));
        assertEquals(newAmount, getAmount(remotePerson2, subId));
        assertEquals(oldAmount, getAmount(localPerson, subId));
        assertEquals(newAmount, bank.getAccount(passport + ":" + subId).getAmount());
    }

    @Test
    public void test16_localPersonCreateAccount() throws RemoteException, BankException {
        final String passport = createRandomPerson().getPassport();
        final String subId = getRandomLongAsString();

        final Person localPerson = getLocalPerson(passport);

        final Account localAccount = localPerson.createAccount(subId);
        assertNotNull(localAccount);

        assertEquals(passport + ":" + subId, localAccount.getId());

        localAccount.setAmount(100);
        assertEquals(100, localAccount.getAmount());

        final Person remotePerson = getRemotePerson(passport);
        assertNull(remotePerson.getAccount(subId));

        assertNull(bank.getAccount(passport + ":" + subId));
    }

    @Test
    public void test17_localPersonCreateAccount() throws RemoteException, BankException {
        final String passport = createRandomPerson().getPassport();
        final String subId = getRandomLongAsString();
        final Person localPerson = getLocalPerson(passport);

        final Account localAccount = localPerson.createAccount(subId);
        assertNotNull(localAccount);
        localAccount.setAmount(100);

        final String fullId = passport + ":" + subId;
        final Account bankAccount = bank.getAccount(fullId);
        assertNull(bankAccount);

        final Person remotePerson = getRemotePerson(passport);
        assertNull(remotePerson.getAccount(subId));
    }

    @Test
    public void test18_remotePersonCreateAccount() throws RemoteException, BankException {
        final String passport = createRandomPerson().getPassport();
        final String subId = getRandomLongAsString();
        final Person remotePerson = getRemotePerson(passport);

        final Account remoteAccount = remotePerson.createAccount(subId);
        assertNotNull(remoteAccount);

        remoteAccount.setAmount(100);

        final String fullId = passport + ":" + subId;
        final Account bankAccount = bank.getAccount(fullId);

        assertNotNull(bankAccount);
        assertEquals(100, bankAccount.getAmount());

        final Person localPerson = getLocalPerson(passport);
        final Account personAccount = localPerson.getAccount(subId);
        assertNotNull(personAccount);
        assertEquals(100, personAccount.getAmount());
    }

    @Test
    public void test19_parallelMultiplePersons() throws RemoteException, BankException {
        final int persons = 10;
        final int accounts = 10;
        final int amount = 100;

        final List<String> passports = new ArrayList<>();
        for (int i = 0; i < persons; i++) {
            final String passport = createRandomPerson().getPassport();
            passports.add(passport);
            for (int j = 0; j < accounts; j++) {
                bank.createAccount(passport, "acc" + j);
            }
        }

        runParallel(persons, (threadIndex) -> {
            final String passport = passports.get(threadIndex);
            final Person remotePerson = getRemotePerson(passport);

            for (int i = 0; i < 100; i++) {
                final String subId = "acc" + (i % accounts);
                final Account account = remotePerson.getAccount(subId);
                account.setAmount(amount);
            }
        });

        for (final String passport : passports) {
            long total = 0;
            for (int j = 0; j < accounts; j++) {
                final Account acc = bank.getAccount(passport + ":acc" + j);
                assertNotNull(acc);
                total += acc.getAmount();
            }
            assertEquals(amount * accounts, total);
        }
    }

    private Person getLocalPerson(final String passport) throws RemoteException {
        return bank.getPerson(passport, PersonType.LOCAL);
    }

    private Person getRemotePerson(final String passport) throws RemoteException {
        return bank.getPerson(passport, PersonType.REMOTE);
    }

    private static String getRandomFirstName() {
        return random(FIRST_NAMES);
    }

    private static String getRandomLastName() {
        return random(LAST_NAMES);
    }

    private static String getRandomLongAsString() {
        return Long.toUnsignedString(RANDOM.nextLong());
    }

    private static <T> T random(final List<T> values) {
        return values.get(RANDOM.nextInt(values.size()));
    }

    private Person createRandomPerson() throws RemoteException, BankException {
        return bank.createPerson(getRandomFirstName(), getRandomLastName(), getRandomLongAsString());
    }

    private static long getAmount(final Person person, final String subId) throws RemoteException {
        return person.getAccount(subId).getAmount();
    }

    private static void checkPerson(final Person person, final String name, final String surname, final String passport) throws RemoteException {
        assertNotNull(person);
        assertEquals(name, person.getName());
        assertEquals(surname, person.getSurname());
        assertEquals(passport, person.getPassport());
    }



}
