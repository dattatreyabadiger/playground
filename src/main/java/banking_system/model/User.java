package banking_system.model;

import lombok.Getter;

import java.util.concurrent.atomic.AtomicInteger;

@Getter
public class User {

    private final int accountId;
    private String name;
    private String email;

    private static final AtomicInteger idGenerator = new AtomicInteger();

    public User(String name, String email) {
        this.name = name;
        this.email = email;
        this.accountId = idGenerator.incrementAndGet();
    }
}
