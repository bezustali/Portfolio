package bank.test;

import bank.Bank;
import bank.RemoteBank;
import bank.exception.BankException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.fail;


public abstract class BaseBankTest {
    protected static final Random RANDOM = new Random(5402875082374582384L);
    private static final int AWAIT_TIMEOUT = 10;

    protected Bank bank;
    private Registry registry;

    @BeforeEach
    public void init() throws RemoteException {
        final int port = 8000 + RANDOM.nextInt(1000);
        registry = LocateRegistry.createRegistry(port);
        bank = new RemoteBank(port);
        UnicastRemoteObject.exportObject(bank, port);
        registry.rebind("//localhost/bank", bank);
    }

    @AfterEach
    public void close() {
        try {
            registry.unbind("//localhost/bank");
            UnicastRemoteObject.unexportObject(bank, true);
            UnicastRemoteObject.unexportObject(registry, true);
        } catch (final RemoteException | NotBoundException ignored) {

        }
    }

    @FunctionalInterface
    protected interface RemoteTask {
        void run(int i) throws RemoteException, BankException, InterruptedException;
    }

    protected void runParallel(final int threads, final RemoteTask task) {
        final ExecutorService executor = Executors.newFixedThreadPool(threads);
        final List<Callable<Void>> tasks = new ArrayList<>();

        final CountDownLatch startLatch = new CountDownLatch(1);

        for (int i = 0; i < threads; i++) {
            final int threadIndex = i;
            tasks.add(() -> {
                startLatch.await();
                task.run(threadIndex);
                return null;
            });
        }

        try {
            startLatch.countDown();
            for (final Future<Void> future : executor.invokeAll(tasks)) {
                future.get();
            }
        } catch (final InterruptedException | ExecutionException e) {
            fail("Error", e.getCause());
        } finally {
            close(executor);
        }
    }

    private static void close(final ExecutorService executor) {
        if (executor != null) {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(AWAIT_TIMEOUT, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
                executor.awaitTermination(AWAIT_TIMEOUT, TimeUnit.SECONDS);
            } catch (final InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
    }
}