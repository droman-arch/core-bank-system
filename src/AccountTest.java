import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;

public class AccountTest {
    private Account account;

    @BeforeEach
    void setup(){
        account = new Account("Alice", new BigDecimal("100.00"));
    }
    @Test
    void shouldDepositSuccessfully(){
        account.deposit(new BigDecimal("50.00"));
        assertEquals(new BigDecimal("150.00"), account.getBalance());
        assertEquals(1, account.getTransactions().size());
    }
    @Test
    void shouldThrowWhenWithdrawMoreThanBalance(){
        FeeStrategy noFee = amount -> BigDecimal.ZERO;
        assertThrows(InsufficientFundsException.class,() -> {
            account.withdraw(new BigDecimal("200.00"), noFee);
        });
    }
    @Test
    void shouldCalculatePercentageFeeCorrectly(){
        account.deposit(new BigDecimal("20.90"));
        FeeStrategy percentageFee = amount -> amount.multiply(new BigDecimal("0.02"));

        account.withdraw(new BigDecimal("100.00"), percentageFee);

        assertEquals(0,new BigDecimal("18.90").compareTo(account.getBalance()));
    }
    @Test
    void shouldFilterTransactionByType(){

    }    
}
