package main;

import java.util.Scanner;
import java.util.function.IntUnaryOperator;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class AccountMenu {

    private final Scanner keyboardInput;
    private final IntUnaryOperator readSelection;

    public AccountMenu(Scanner keyboardInput, IntUnaryOperator readSelection) {
        this.keyboardInput = keyboardInput;
        this.readSelection = readSelection;
    }

    public BankAccount selectAccount(BankUser user) {
        for (int i = 0; i < user.getAccountNumber(); i++) {
            BankAccount account = user.getAccount(i);
            System.out.println(getAccountLabel(account, i));
        }

        return readAccount(user, "Choose an account number: ");
    }

    public void performRenameAccount(BankUser user) {
        BankAccount account = selectAccount(user);

        keyboardInput.nextLine();
        System.out.print("Enter the account nickname: ");
        String nickname = keyboardInput.nextLine();

        try {
            account.setNickname(nickname);
            System.out.println("Account nickname: " + account.getNickname());
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    public void performSelectAccount(BankUser user) {
        displayOpenAccounts(user);

        if (user.getActiveAccount() == null) {
            return;
        }

        BankAccount selectedAccount = readAccount(user, "Choose an account number: ");

        try {
            user.setActiveAccount(selectedAccount);
            System.out.println("Active account updated.");
            displayLowBalanceWarning(selectedAccount);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    public void displayActiveAccount(BankUser user) {
        BankAccount activeAccount = user.getActiveAccount();

        if (activeAccount == null) {
            System.out.println("Active account: None");
            return;
        }

        for (int i = 0; i < user.getAccountNumber(); i++) {
            BankAccount account = user.getAccount(i);

            if (account == activeAccount) {
                System.out.println(
                        "Active account: " + getAccountLabel(account, i));
                return;
            }
        }
    }

    private void displayOpenAccounts(BankUser user) {
        BankAccount activeAccount = user.getActiveAccount();
        if (activeAccount == null) {
            System.out.println("No open accounts.");
            return;
        }

        for (int i = 0; i < user.getAccountNumber(); i++) {
            BankAccount account = user.getAccount(i);
            if (!account.isClosed()) {
                String label = getAccountLabel(account, i);

                if (account == activeAccount) {
                    label += " (active)";
                }
                System.out.println(label);
            }
        }
    }

    private String getAccountLabel(BankAccount account, int index) {
        String label = "Account " + (index + 1);
        String nickname = account.getNickname();

        if (!nickname.isEmpty()) {
            label += " (" + nickname + ")";
        }

        return label;
    }

    private BankAccount readAccount(BankUser user, String prompt) {
        System.out.println(prompt);
        int selection = readSelection.applyAsInt(user.getAccountNumber());
        return user.getAccount(selection - 1);
    }

    public BankAccount selectTransferDestination(BankUser user) {
        displayOpenAccounts(user);
        return readAccount(user, "Choose the destination account number:");
    }

    public void displayAccountOptions() {
        System.out.println("1. Make a deposit");
        System.out.println("2. Make a withdrawal");
        System.out.println("3. Check account balance");
        System.out.println("4. View transaction history");
        System.out.println("5. Create an additional account");
        System.out.println("6. Close an existing account");
        System.out.println("7. Transfer money");
    }

    public void performCloseAccount(BankUser user) {
        BankAccount account = user.getActiveAccount();
        account.close();
        System.out.println("Account successfully closed.");
    }

    public void performSetSavingsGoal(BankUser user) {
        BankAccount account = selectAccount(user);
        System.out.print("Enter the savings goal amount: ");
        if (!keyboardInput.hasNextDouble()) {
            keyboardInput.next();
            System.out.println("Please enter a number.");
            return;
        }

        double amount = keyboardInput.nextDouble();
        try {
            account.getSettings().setSavingsGoal(amount);
            System.out.printf("Savings goal set to $%.2f%n", amount);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    public void performManageLowBalanceAlert(BankUser user) {
        BankAccount account = selectAccount(user);

        System.out.println("1. Set or update low-balance alert");
        System.out.println("2. Disable low-balance alert");
        System.out.println("3. Cancel");

        int selection = readSelection.applyAsInt(3);
        if (selection == 1) {
            setLowBalanceAlert(account);
        } else if (selection == 2) {
            account.getSettings().disableLowBalanceAlert();
            System.out.println("Low-balance alert disabled.");
        }
    }

    private void setLowBalanceAlert(BankAccount account) {
        System.out.print("Enter the low-balance threshold: ");
        if (!keyboardInput.hasNextDouble()) {
            keyboardInput.next();
            System.out.println("Please enter a valid number.");
            return;
        }

        double threshold = keyboardInput.nextDouble();
        try {
            account.getSettings().setLowBalanceThreshold(threshold);
            System.out.printf("Low-balance alert set to $%.2f%n", threshold);
            displayLowBalanceWarning(account);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void displayLowBalanceWarning(BankAccount account) {
        if (account.getSettings().isLowBalance(account.getBalance())) {
            System.out.printf(
                    "WARNING: Your balance of $%.2f is below your low-balance threshold.%n",
                    account.getBalance());
        }
    }

    public static void displayTransferWarnings(BankAccount source, BankAccount destination) {
        displayLowBalanceWarning(source);
        displayLowBalanceWarning(destination);
    }

    public void transactionHistoryMenu(BankUser user) {
        System.out.println("Transaction History Options:");
        System.out.println("1. View all transactions");
        System.out.println("2. View five most recent transactions");
        System.out.println("3. Filter transactions by date");
        System.out.println("4. Return to main menu");
    
        int selection = readSelection.applyAsInt(4);
        BankAccount account = user.getActiveAccount();
    
        if (selection == 1) {
            displayLowBalanceWarning(account);
            printTransactionHistory("Transaction History:", account.getTransactionHistory());
        } else if (selection == 2) {
            printTransactionHistory("Five most recent transactions:", account.getRecentTransactions());
        } else if (selection == 3) {
            viewTransactionsByDate(account);
        }
    }
    
    private void viewTransactionsByDate(BankAccount account) {
        System.out.print("Enter start date (YYYY-MM-DD): ");
        String start = keyboardInput.next();
        System.out.print("Enter end date (YYYY-MM-DD): ");
        String end = keyboardInput.next();
    
        try {
            LocalDate startDate = LocalDate.parse(start);
            LocalDate endDate = LocalDate.parse(end);
            List<Transaction> history = account.getTransactionsByDate(startDate, endDate);
            printTransactionHistory("Transactions from " + startDate + " to " + endDate + ":", history);
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date. Please use YYYY-MM-DD.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }
    
    private void printTransactionHistory(String heading, List<Transaction> history) {
        System.out.println(heading);
        if (history.isEmpty()) {
            System.out.println("No transactions.");
            return;
        }
    
        for (Transaction transaction : history) {
            System.out.println(transaction);
        }
    }
}
