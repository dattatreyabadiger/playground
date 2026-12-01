package banking_system.service;

import banking_system.model.User;
import banking_system.repository.AccountRepository;

import java.math.BigDecimal;

public class BankingService implements IBankingService {

    private final AccountRepository accountRepository;

    public BankingService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public void createAccount(User user) {
        accountRepository.createAccount(user);
    }

    @Override
    public void deposit(User user, BigDecimal amount) {
        validateAmount(amount);
        accountRepository.deposit(user, amount);
    }

    @Override
    public void withdraw(User user, BigDecimal amount) {
        validateAmount(amount);
        accountRepository.withdraw(user, amount);
    }

    @Override
    public void transfer(User sourceUser, User targetUser, BigDecimal amount) {
        validateAmount(amount);
        accountRepository.transfer(sourceUser, targetUser, amount);
    }

    @Override
    public BigDecimal getBalance(User user) {
        return accountRepository.getBalance(user);
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0)
            throw new IllegalArgumentException("Amount must be positive");
    }
}
