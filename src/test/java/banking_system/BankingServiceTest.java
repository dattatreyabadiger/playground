package banking_system;

import banking_system.model.User;
import banking_system.repository.AccountRepository;
import banking_system.repository.InMemoryAccountRepository;
import banking_system.service.BankingService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class BankingServiceTest {

    private final BankingService bankingService;
    User user1 = new User("D", "d@g");
    User user2 = new User("E", "e@g");
    User user3 = new User("F", "f@g");


    public BankingServiceTest() {
        AccountRepository accountRepository = new InMemoryAccountRepository();
        this.bankingService = new BankingService(accountRepository);

        bankingService.createAccount(user1);
        bankingService.createAccount(user2);
        bankingService.deposit(user1, BigDecimal.valueOf(1000));
        bankingService.deposit(user2, BigDecimal.valueOf(500));
    }

    @Test
    public void depositTest() {
        bankingService.deposit(user1, BigDecimal.valueOf(100));
        assertEquals(BigDecimal.valueOf(1100), bankingService.getBalance(user1));
    }

    @Test
    public void depositTest_noAccountExists() {
        assertThrows(IllegalArgumentException.class,
                     () -> bankingService.deposit(user3, BigDecimal.valueOf(100)));

        assertEquals(BigDecimal.valueOf(1000), bankingService.getBalance(user1));
    }

    @Test
    public void withdrawTest() {
        bankingService.withdraw(user1, BigDecimal.valueOf(100));
        assertEquals(BigDecimal.valueOf(900), bankingService.getBalance(user1));
    }

    @Test
    public void withdrawTest_noAccountExists() {
        assertThrows(IllegalArgumentException.class,
                     () -> bankingService.withdraw(user3, BigDecimal.valueOf(100)));
        assertEquals(BigDecimal.valueOf(1000), bankingService.getBalance(user1));
    }

    @Test
    public void withdrawTest_noRequiredBalance() {
        assertThrows(IllegalStateException.class,
                     () -> bankingService.withdraw(user1, BigDecimal.valueOf(1100)));
        assertEquals(BigDecimal.valueOf(1000), bankingService.getBalance(user1));
    }

    @Test
    public void transferTest() {
        bankingService.transfer(user1, user2, BigDecimal.valueOf(100));
        assertEquals(BigDecimal.valueOf(900), bankingService.getBalance(user1));
        assertEquals(BigDecimal.valueOf(600), bankingService.getBalance(user2));
    }

    @Test
    public void transferTest_noAccountExists() {
        assertThrows(IllegalArgumentException.class,
                     () -> bankingService.transfer(user1, user3, BigDecimal.valueOf(100)));
        assertEquals(BigDecimal.valueOf(1000), bankingService.getBalance(user1));
    }

    @Test
    public void transferTest_noRequiredBalance() {
        assertThrows(IllegalArgumentException.class,
                     () -> bankingService.transfer(user1, user3, BigDecimal.valueOf(1100)));
        assertEquals(BigDecimal.valueOf(1000), bankingService.getBalance(user1));
    }

    @Test
    public void parallelTests() throws Exception {
        ExecutorService executorService = Executors.newVirtualThreadPerTaskExecutor();
        CountDownLatch latch = new CountDownLatch(1); // makes all threads wait; just to bring more parallelism

        Future<Void> withdraws = executorService.submit(() -> {
            latch.await();
            bankingService.withdraw(user1, BigDecimal.valueOf(100));
            bankingService.withdraw(user2, BigDecimal.valueOf(100));
            return null;
        });
        Future<Void> deposits = executorService.submit(() -> {
            latch.await();
            bankingService.deposit(user1, BigDecimal.valueOf(200));
            bankingService.deposit(user2, BigDecimal.valueOf(300));
            return null;
        });
        Future<Void> transfers = executorService.submit(() -> {
            latch.await();
            bankingService.transfer(user1, user2, BigDecimal.valueOf(200));
            return null;
        });

        latch.countDown();
        withdraws.get();
        deposits.get();
        transfers.get();

        assertEquals(BigDecimal.valueOf(900), bankingService.getBalance(user1));
        assertEquals(BigDecimal.valueOf(900), bankingService.getBalance(user2));
    }
}
