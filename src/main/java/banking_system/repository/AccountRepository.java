package banking_system.repository;

import banking_system.model.User;

import java.math.BigDecimal;

public interface AccountRepository {

    void createAccount(User user);

    void deposit(User user, BigDecimal amount);

    void withdraw(User user, BigDecimal amount);

    void transfer(User sourceUser, User targetUser, BigDecimal amount);

    BigDecimal getBalance(User user);
}
