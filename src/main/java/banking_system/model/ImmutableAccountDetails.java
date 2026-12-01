package banking_system.model;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Setter
@Getter
public final class ImmutableAccountDetails {

    private final User user;
    private final BigDecimal balance;

    public ImmutableAccountDetails(User user, BigDecimal balance) {
        this.user = user;
        this.balance = balance;
    }

}
