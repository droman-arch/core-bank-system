import java.math.BigDecimal;
import java.util.UUID;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Optional;
//import java.util.stream.Collectors;
import java.util.concurrent.locks.ReentrantLock;
enum TransactionType {
    DEPOSIT,
    WITHDRAWAL,
    TRANSFER,
}
record Transaction( UUID id, Instant timestamp, BigDecimal amount, TransactionType type, String description) {
    //add compact constrcuctor later
     }
class Account{
   private final  ReentrantLock lock = new ReentrantLock();
   private final UUID accountId = UUID.randomUUID();
   private final String holderName;
   private BigDecimal balance;
   private  List <Transaction> translist = new ArrayList<>();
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
    if(amount.compareTo(BigDecimal.ZERO) <= 0 || amount == null){
        throw new IllegalArgumentException("Invalid amount.Amount must be greater than zero");
    }
    Objects.requireNonNull(feeStrategy, "Fee Strategy cannot be null");
     BigDecimal fee = feeStrategy.calculateFee(amount);
     BigDecimal totalDebit = amount.add(fee);
    if(totalDebit.compareTo(this.balance) > 0){
        throw new InsufficientFundsException(this.balance, totalDebit);
    }
    this.balance = this.balance.subtract(totalDebit);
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
public void transfer(Account from, Account to, BigDecimal amount){
   if(from.getUuid() == to.getUuid()){
    throw new IllegalArgumentException("Self-transfer not allowed");
   }
   Account firstLock = from.getUuid().compareTo(to.getUuid()) > 0 ? from : to;
   Account secondLock = from.getUuid().compareTo(to.getUuid()) > 0 ? to : from;

   firstLock.getLock().lock();
   try{
    secondLock.getLock().lock();
    try{
        from.withdraw(amount, new PercentageFeeStrategy());
        to.deposit(amount);
    }finally{
        secondLock.getLock().unlock();
    }
   }finally{
    firstLock.getLock().unlock();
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
  public ReentrantLock getLock(){
    return this.lock;
  }
  public List<Transaction> getTransactions(){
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

