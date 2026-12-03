import java.math.BigDecimal;
import java.util.UUID;
import java.time.Instant;
import java.util.List;
import java.util.Collections;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.concurrent.locks.ReentrantLock;
enum TransactionType {
    DEPOSIT,
    WITHDRAWAL,
    TRANSFER,
}
record Transaction( UUID Id, Instant timestamp, BigDecimal amount, TransactionType type, String description) {
    //add compact constrcuctor later
     }
class Account{
   private final  ReentrantLock lock = new ReentrantLock();
   private final UUID accountId = UUID.randomUUID();
   private final String holderName;
   private BigDecimal balance;
   private  List <Transaction> translist;
    Account(String holderName, BigDecimal initialBalance){
        this.holderName = holderName;
        this.balance = initialBalance;
        //Check if the initial balance is valid
        if(initialBalance.compareTo(BigDecimal.ZERO) < 0 || initialBalance == null){                        
            throw new IllegalArgumentException("Invalid initial balance ");
        }
    }
 public void deposit(BigDecimal amount){
    //Check if the amount is valid
    if(amount.compareTo(BigDecimal.ZERO) < 0){
        throw new IllegalArgumentException("Invalid amount.Amount must be greater than zero");
    }else{
        balance = balance.add(amount);
    }
    //Record the transaction
     Transaction tx = new Transaction(
        UUID.randomUUID(),
        Instant.now(),
        amount,
        TransactionType.DEPOSIT,
        "Deposit of " + amount + " to account " + accountId
          );  
           translist.add(tx);        
  }
 public void withdraw(BigDecimal amount, FeeStrategy feeStrategy){
    lock.lock();
try{
    //Check if the amount is valid
     BigDecimal fee = feeStrategy.calculateFee(amount);
     BigDecimal totalDebit = amount.add(fee);
    if(amount.compareTo(BigDecimal.ZERO) <= 0){
        throw new IllegalArgumentException("Invalid amount.Amount must be greater than zero");
    }else if(totalDebit.compareTo(this.balance) > 0){
        throw new InsufficientFundsException(this.balance, totalDebit);
    }else{
        balance = balance.subtract(totalDebit);
    }
    //Record the transaction
        Transaction tx = new Transaction(
            UUID.randomUUID(),
            Instant.now(),
            amount,
            TransactionType.WITHDRAWAL,
            "Withdrawal of " + amount + " from account " + accountId
        );
        translist.add(tx);
  }finally{
    lock.unlock();
  }
}
  public UUID getUuid(){
    return this.accountId;
  }
  public String getHoldername(){
    return this.holderName;
  }
  public BigDecimal getBalance(){
    return this.balance;
  }
  public List<Transaction> accessList(){
    return Collections.unmodifiableList(this.translist);
 } 
 public List<Transaction> filterByType(TransactionType type){
    return this.translist.stream()
              .filter(tx -> tx.type() == type)
              .toList();
}
 public BigDecimal getTotalDeposited(){
    return this.translist.stream()
              .filter(tx -> tx.type() == TransactionType.DEPOSIT)
              .map(tx -> tx.amount())
              .reduce(BigDecimal.ZERO, (subtotal, amount) -> subtotal.add(amount)); 
}
public Optional<Transaction> findLargestTransaction(){
    return this.translist.stream()
              .max((tx1, tx2) -> tx1.amount().compareTo(tx2.amount()));
}
}

