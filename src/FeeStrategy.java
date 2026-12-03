import java.math.BigDecimal;

@FunctionalInterface 
public interface FeeStrategy {
    BigDecimal calculateFee(BigDecimal amount);
}
class FlatFeeStrategy implements FeeStrategy{
     private final BigDecimal fee;
     public FlatFeeStrategy(BigDecimal fee){
        if(fee == null || fee.compareTo(BigDecimal.ZERO) < 0){
            throw new IllegalArgumentException("Fee cannot be negative");
        }
        this.fee = fee;
     }

    @Override 
   public  BigDecimal calculateFee(BigDecimal amount){
        return fee;
     }
}
class PercentageFeeStrategy implements FeeStrategy{
     private final BigDecimal percentage = new BigDecimal("0.02");
     @Override 
    public BigDecimal calculateFee(BigDecimal amount){
        return amount.multiply(percentage);
     }
}