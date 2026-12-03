import java.math.BigDecimal;
public class InsufficientFundsException extends RuntimeException {
    private final BigDecimal currentBalance;
    private final BigDecimal attemptedAmount;
     
    public InsufficientFundsException(BigDecimal currentBalance, BigDecimal attemptedAmount){
        super(String.format("Cannot withdraw %s: available balance is %s", attemptedAmount, currentBalance));
        this.currentBalance = currentBalance;
        this.attemptedAmount = attemptedAmount;
    }
    public BigDecimal getCurrentBalance(){
        return this.currentBalance;
    }
    public BigDecimal getAttemptedAmount(){
        return this.attemptedAmount;
    }
}
