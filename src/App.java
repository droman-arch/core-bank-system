import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.Scanner;
import java.util.UUID;
public class App {
    private static final BankService bank = new BankService();
    private static final Scanner scanner = new Scanner(System.in); 
    public static void main(String[] args) throws Exception {
        boolean running = true;
        System.out.println("============================================");
        System.out.println("        WELCOME TO APEX DIGITAL BANK        ");
        System.out.println("============================================");
        while(running){
            printMenu();
            System.out.print("\nChoose an option");
            String input = scanner.nextLine().trim();

            try{
                switch(input){
                    case "1" -> handleOpenAccount();
                    case "2" -> handleDeposit();
                    case "3" -> handleWithdraw();
                    case "4" -> handleTransfer();
                    case "5" -> handleExportStatement();
                    case "6" -> {
                        System.out.println("Thank yoou for using Apex Bank.GoodBye!");
                        running = false;
                    }
                    default -> System.out.println("Invalid option. PLease try again");
                }
            }catch(Exception e){
                System.out.println(" ERROR: " + e.getMessage());
            }
            System.out.println();
        }
        
    }
    private static void printMenu(){
        System.out.println("\n--- MAIN MENU ---");
        System.out.println("1. Open New Account");
        System.out.println("2. Deposit Funds");
        System.out.println("3. Withdraw Funds");
        System.out.println("4. Transfer Funds");
        System.out.println("5. Export Statement to CSV");
        System.out.println("6. Exit");
    }
    private static void handleOpenAccount(){
        System.out.print("Enter account holder name: ");
        String name = scanner.nextLine();
        System.out.print("Enter initial deposit amount: ");
        BigDecimal initialDeposit = new BigDecimal(scanner.nextLine());
        Account acc = bank.openAccount(name, initialDeposit);
        System.out.println(" Account successfully created.");
        System.out.println("Account ID: " + acc.getUuid());
        System.out.println("Balance: $" + acc.getBalance());
    }
    private static void handleTransfer(){
        System.out.println("Enter account number of sender:");
        UUID srcId = UUID.fromString(scanner.nextLine());
        bank.findAccount(srcId)
            .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        System.out.println("Enter account number of recipient:");
        UUID desId = UUID.fromString(scanner.nextLine());
        bank.findAccount(desId)
            .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        System.out.println("Enter amount:");
        BigDecimal amt = new BigDecimal(scanner.nextLine());
        FlatFeeStrategy fee = new FlatFeeStrategy(new BigDecimal("1.00"));
        bank.transfer(srcId, desId, amt, fee);
        System.out.println("Transfer of " + amt + " from " + srcId + " to " + desId + " completed.");
    }
    private static void handleDeposit(){
        System.out.println("Enter Account number:");
        UUID id = UUID.fromString(scanner.nextLine());
        Account acc = bank.findAccount(id)
        .orElseThrow(() -> new IllegalArgumentException("Account not found."));
        System.out.println("Enter amount to deposit:");
        BigDecimal amt = new BigDecimal(scanner.nextLine());
        acc.deposit(amt);
        System.out.println("Deposit of " + amt + "completed.\nCurrent Balance :" + acc.getBalance());
    }
    private static void handleWithdraw(){
        System.out.println("Enter account number:");
        UUID id = UUID.fromString(scanner.nextLine());
        Account acc = bank.findAccount(id)
        .orElseThrow(() -> new IllegalArgumentException("Account not found."));
        System.out.println("Enter amount to withdraw :");
        BigDecimal amt = new BigDecimal(scanner.nextLine());
        FeeStrategy fee = new FlatFeeStrategy(new BigDecimal("1.00"));
        acc.withdraw(amt, fee);
        System.out.println("Withdrawal of "+ amt + "successfull\nCurrent Balance: " +acc.getBalance());
        
    }
    private static void handleExportStatement() throws IOException{
        System.out.println("Enter account number to export :");
        UUID id = UUID.fromString(scanner.nextLine().trim());
        bank.findAccount(id)
            .orElseThrow(() -> new IllegalArgumentException("Account not found "));
        System.out.println("Enter the file name");
        String fileName = scanner.nextLine().trim();
        Path targePath = Path.of(fileName);
        bank.exportStatement(id, targePath);
        System.out.println("Successfully exported to "+ targePath.toAbsolutePath());    
    }
}