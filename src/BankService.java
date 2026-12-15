import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

public class BankService {
    private Map <UUID, Account> accounts = new ConcurrentHashMap<>();

    public Account openAccount(String holderName, BigDecimal initialDeposit){
         Account acc = new Account(holderName, initialDeposit);
         accounts.put(acc.getUuid(), acc);
         return acc;
    }
    public Optional<Account> findAccount(UUID id){
            return Optional.ofNullable(accounts.get(id));
    }
    public void transfer(UUID fromId, UUID toId, BigDecimal amount, FeeStrategy feeStrategy){
        Account sender = findAccount(fromId)
        .orElseThrow(() -> new IllegalArgumentException("Sender account not found" + fromId));
        Account reciever = findAccount(toId)
        .orElseThrow(() -> new IllegalArgumentException("Reciever account not found" + toId));
        Account firstLock = fromId.compareTo(toId) > 0 ? sender : reciever;
        Account secondLock = fromId.compareTo(toId) > 0 ? reciever :sender;
        firstLock.getLock().lock();
        try{
            secondLock.getLock().lock();
            try{
                sender.withdraw(amount, feeStrategy);
                reciever.deposit(amount);
            }finally{
                secondLock.getLock().unlock();
            }
        }finally{
            firstLock.getLock().unlock();
        }
    }
     public void exportStatement(UUID accountId, Path targetPath) throws IOException{
            //first find account
            Account account = findAccount(accountId)
                        .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountId));
            //csv header
            List<String> lines = new ArrayList<>();
            lines.add("ID,Timestamp,Type,Amount,Description");
            List<String> transactionRows = account.getTransactions().stream()
                        .map(tx -> String.format("%s,%s,%s,%s,%s",tx.id(),tx.timestamp(),tx.type(), tx.amount(),tx.description()))
                        .toList();
            lines.addAll(transactionRows);
            Files.write(targetPath,lines);
        }
    
}
