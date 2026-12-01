package banking_system.model;

import lombok.Getter;

import java.math.BigDecimal;
import java.util.concurrent.locks.ReentrantReadWriteLock;

@Getter
public class AccountDetails {

    private final User user;
    private BigDecimal balance;
    private final ReentrantReadWriteLock lock;

    public AccountDetails(User user, BigDecimal balance) {
        this.user = user;
        this.balance = balance;
        this.lock = new ReentrantReadWriteLock();
    }

    public void lockForRead() {
        this.lock.readLock().lock();
    }

    public void lockForWrite() {
        this.lock.writeLock().lock();
    }

    public void unlockForRead() {
        this.lock.readLock().unlock();
    }

    public void unlockForWrite() {
        this.lock.writeLock().unlock();
    }

    public void addBalance(BigDecimal amount) {
        this.balance = this.balance.add(amount);
    }

    public void deductBalance(BigDecimal amount) {
        this.balance = this.balance.subtract(amount);
    }

}
