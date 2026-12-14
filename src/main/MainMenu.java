package main;

import java.util.List;
import java.util.Scanner;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class MainMenu {

private static final int EXIT_SELECTION = 12;
private static final int MAX_SELECTION = 12;
    

    private Bank bank;
    private BankUser user;
    private Scanner keyboardInput;
    private AdminMenu adminMenu;
    private AccountMenu accountMenu;

    public MainMenu() {
        this.bank = new Bank();
        this.keyboardInput = new Scanner(System.in);
        this.adminMenu = new AdminMenu(bank, keyboardInput, this::getUserSelection);
        this.accountMenu = new AccountMenu(keyboardInput, this::getUserSelection);
    }

public void displayOptions() {
    System.out.println("Welcome to the 237 Bank App!");
    accountMenu.displayActiveAccount(user);

    accountMenu.displayAccountOptions();

    if (user.isAdmin()) {
        System.out.println("8. Collect an account fee (administrator)");
        System.out.println("9. Add an interest payment (administrator)");
    }

    int logoutSelection = getLogoutSelection();

    System.out.println((logoutSelection - 2) + ". Select active account");
    System.out.println((logoutSelection - 1) + ". Rename an account");
    System.out.println(logoutSelection + ". Log out");
}

private int getLogoutSelection() {
    return user.isAdmin() ? EXIT_SELECTION : 10;
}

    public int getUserSelection(int max) {
        int selection = -1;
        while (selection < 1 || selection > max) {
            System.out.print("Please make a selection: ");
            if (keyboardInput.hasNextInt()) {
                selection = keyboardInput.nextInt();
            } else {
                System.out.println("Please enter a valid number between 1 and " + max + ".");
                keyboardInput.next();
            }
        }
        return selection;
    }


    public void processInput(int selection) {
        int logout = getLogoutSelection();
        if (selection == logout - 2) {
            accountMenu.performSelectAccount(user);
            return;
        }
        if (selection == logout - 1) {
            accountMenu.performRenameAccount(user);
            return;
        }
    
        boolean needsActiveAccount = selection == 1 || selection == 2
                || selection == 4 || selection == 6 || selection == 7;
        if (needsActiveAccount && user.getActiveAccount() == null) {
            System.out.println("No open accounts. Create an account first.");
            return;
        }
        performBankingAction(selection);
    }
    
    private void performBankingAction(int selection) {
        switch (selection) {
            case 1:
                performDeposit();
                break;
            case 2:
                performWithdrawal();
                break;
            case 3:
                displayBalance();
                break;
            case 4:
                viewTransactionHistory();
                break;
            default:
                performAccountOrAdminAction(selection);
        }
    }
    
    private void performAccountOrAdminAction(int selection) {
        if (selection == 5) {
            performCreateAccount();
        } else if (selection == 6) {
            performCloseAccount();
        } else if (selection == 7) {
            performTransfer();
        } else if (selection == 8 && user.isAdmin()) {
            adminMenu.performFeeCollection();
        } else if (selection == 9 && user.isAdmin()) {
            adminMenu.performInterestPayment();
        }
    }

    public void performDeposit() {
        BankAccount account = user.getActiveAccount();
        while (true) {
            System.out.print("How much would you like to deposit: ");
            if (!keyboardInput.hasNextDouble()) {
                keyboardInput.next();
                System.out.println("Please enter a number.");
                continue;
            }
    
            double amount = keyboardInput.nextDouble();
            if (Double.isFinite(amount) && amount > 0) {
                account.deposit(amount);
                return;
            }
            System.out.println("Deposit must be a positive, finite amount.");
        }
    }

    public void performTransfer() {
        if (user.getAccountNumber() < 2) {
            System.out.println("Error: You need at least two accounts to make a transfer.");
            return;
        }
    
        double amount = readTransferAmount();
        BankAccount source = user.getActiveAccount();
        BankAccount destination = accountMenu.selectTransferDestination(user);
    
        try {
            source.transfer(amount, destination);
            System.out.println("Transfer successful. Your new balance: $" + source.getBalance());
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private double readTransferAmount() {
        double amount = -1;
        while (amount < 0) {
            System.out.print("How much would you like to transfer: ");
            amount = keyboardInput.nextDouble();
        }
        return amount;
    }

    public void performCloseAccount() {
        BankAccount userAccount = user.getActiveAccount();
        userAccount.close();
        System.out.println("Account successfully closed.");
    }

    public void performCreateAccount() {
        user.createAccount();

        System.out.println("Account created successfully!");
        System.out.println("You now have "
                + user.getAccountNumber() + " accounts.");
    }

    public void viewTransactionHistory() {
        BankAccount userAccount = user.getActiveAccount();
        List<Transaction> history = userAccount.getTransactionHistory();

        System.out.println("Transaction History:");

        if (history.isEmpty()) {
            System.out.println("No transactions.");
            return;
        }

        for (Transaction transaction : history) {
            System.out.println(transaction);
        }
    }

    public void viewTransactionsByDate() {
    System.out.print("Enter start date (YYYY-MM-DD): ");
    String start = keyboardInput.next();

    System.out.print("Enter end date (YYYY-MM-DD): ");
    String end = keyboardInput.next();

    try {
        LocalDate startDate = LocalDate.parse(start);
        LocalDate endDate = LocalDate.parse(end);

        BankAccount userAccount = user.getActiveAccount();

        List<Transaction> history =
                userAccount.getTransactionsByDate(startDate, endDate);

        System.out.println("Transactions from " + startDate
                + " to " + endDate + ":");

        if (history.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }

        for (Transaction transaction : history) {
            System.out.println(transaction);
        }

    } catch (DateTimeParseException e) {
        System.out.println("Invalid date. Please use YYYY-MM-DD.");
    } catch (IllegalArgumentException e) {
        System.out.println(e.getMessage());
    }
}

    public void displayBalance() {
        BankAccount selectedAccount = accountMenu.selectAccount(user);

        System.out.println("Current balance: " + selectedAccount.getBalance());
    }

    public void performWithdrawal() {
        BankAccount userAccount = user.getActiveAccount();
        double withdrawalAmount = -1;

        while (withdrawalAmount <= 0) {
            System.out.print("How much would you like to withdraw: ");
            withdrawalAmount = keyboardInput.nextDouble();
        }

        try {
            userAccount.withdraw(withdrawalAmount);
        } catch (IllegalArgumentException e) {
            System.out.println("Withdrawal must be positive and cannot exceed the current balance.");
        }
    }

    public void run() {
        while (true) {
            System.out.println("\n=== Welcome to the 237 Bank App ===");
            System.out.println("1. Log in");
            System.out.println("2. Register a new customer");
            System.out.println("3. Exit the app");
            int selection = getUserSelection(3);
            if (selection == 3) {
                System.out.println("Goodbye!");
                return;
            }
            if (selection == 2) {
                handleRegister();
            } else if (handleLogin()) {
                runBankingMenu();
            }
        }
    }

    private boolean handleLogin() {
        System.out.print("Enter username: ");
        String username = keyboardInput.next();
        System.out.print("Enter password: ");
        String password = keyboardInput.next();

        try {
            this.user = bank.login(username, password);
            System.out.println("Login successful! Welcome, " + username + ".");
            return true;
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }

    private void handleRegister() {
        System.out.print("Choose a username: ");
        String username = keyboardInput.next();
        System.out.print("Choose a password: ");
        String password = keyboardInput.next();

        try {
            bank.register(username, password);
            System.out.println("Registration successful! You can now log in.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void runBankingMenu() {
        int logoutSelection = getLogoutSelection();
        int maxSelection = user.isAdmin() ? MAX_SELECTION : logoutSelection;
        int selection = -1;
    
        while (selection != logoutSelection) {
            displayOptions();
            selection = getUserSelection(maxSelection);
            processInput(selection);
        }
    
        this.user = null;
        System.out.println("You have been logged out.");
    }

    public static void main(String[] args) {
        MainMenu bankApp = new MainMenu();
        bankApp.run();
    }

}