package banking_system.repository;

import banking_system.model.AccountDetails;
import banking_system.model.User;

import java.math.BigDecimal;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryAccountRepository implements AccountRepository {

    private final ConcurrentHashMap<Integer, AccountDetails> accountDetailsMap;

    public InMemoryAccountRepository() {
        this.accountDetailsMap = new ConcurrentHashMap<>();
    }

    @Override
    public void createAccount(User user) {
        AccountDetails existing = accountDetailsMap.putIfAbsent(user.getAccountId(),
                                                                new AccountDetails(user, BigDecimal.ZERO));
        if (existing != null)
            throw new IllegalArgumentException("User ID already exists");
    }

    @Override
    public void deposit(User user, BigDecimal amount) {
        AccountDetails accountDetails = getAccountDetails(user);
        accountDetails.lockForWrite();

        try {
            accountDetails.addBalance(amount);
        } finally {
            accountDetails.unlockForWrite();
        }
    }

    @Override
    public void withdraw(User user, BigDecimal amount) {
        AccountDetails accountDetails = getAccountDetails(user);
        accountDetails.lockForWrite();

        try {
            validateRequiredAmount(accountDetails, amount);
            accountDetails.deductBalance(amount);
        } finally {
            accountDetails.unlockForWrite();
        }
    }

    @Override
    public void transfer(User sourceUser, User targetUser, BigDecimal amount) {
        AccountDetails srcAccountDetails = getAccountDetails(sourceUser);
        AccountDetails targetAccountDetails = getAccountDetails(targetUser);

        AccountDetails first;
        AccountDetails second;
        if (sourceUser.getAccountId() < targetUser.getAccountId()) {
            first = srcAccountDetails;
            second = targetAccountDetails;
        } else {
            first = targetAccountDetails;
            second = srcAccountDetails;
        }

        first.lockForWrite();
        try {
            second.lockForWrite();
            try {
                validateRequiredAmount(srcAccountDetails, amount);
                srcAccountDetails.deductBalance(amount);
                targetAccountDetails.addBalance(amount);
            } finally {
                second.unlockForWrite();
            }
        } finally {
            first.unlockForWrite();
        }
    }

    @Override
    public BigDecimal getBalance(User user) {
        AccountDetails accountDetails = getAccountDetails(user);
        accountDetails.lockForRead();

        try {
            return accountDetails.getBalance();
        } finally {
            accountDetails.unlockForRead();
        }
    }

    private AccountDetails getAccountDetails(User user) {
        int accountId = user.getAccountId();
        AccountDetails accountDetails = accountDetailsMap.get(accountId);

        if (accountDetails == null)
            throw new IllegalArgumentException("Account does not exist. ID = " + accountId);
        return accountDetails;
    }

    private static void validateRequiredAmount(AccountDetails accountDetails, BigDecimal amount) {
        if (accountDetails.getBalance()
                          .compareTo(amount) < 0)
            throw new IllegalStateException("Account does not have balance for requested amount");
    }
}
