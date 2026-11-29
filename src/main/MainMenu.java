package main;

import java.util.List;
import java.util.Scanner;

public class MainMenu {

    private static final int EXIT_SELECTION = 11;
    private static final int MAX_SELECTION = 11;

    private BankUser user;
    private Scanner keyboardInput;

    public MainMenu() {
        this.user = new BankUser();
        this.keyboardInput = new Scanner(System.in);
    }

    public void displayOptions() {
        System.out.println("Welcome to the 237 Bank App!");
        displayActiveAccount();

        System.out.println("1. Make a deposit");
        System.out.println("2. Make a withdrawal");
        System.out.println("3. Check account balance");
        System.out.println("4. View transaction history");
        System.out.println("5. Create an additional account");
        System.out.println("6. Close an existing account");
        System.out.println("7. Transfer money");
        System.out.println("8. Collect an account fee (administrator)");
        System.out.println("9. Add an interest payment (administrator)");
        System.out.println("10. Select active account");
        System.out.println("11. Exit the app");
    }

    public int getUserSelection(int max) {
        int selection = -1;
        while (selection < 1 || selection > max) {
            System.out.print("Please make a selection: ");
            selection = keyboardInput.nextInt();
        }
        return selection;
    }

    public void processInput(int selection) {
        BankAccount account = user.getActiveAccount();

        if (account == null && selection != 5 && selection != 10 && selection != EXIT_SELECTION) {
            System.out.println("No open accounts. Create an account first.");
            return;
        }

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
            case 5:
                performCreateAccount();
                break;
            case 6:
                performCloseAccount();
                break;
            case 7:
                performTransfer();
                break;
            case 8:
                performFeeCollection();
                break;
            case 9:
                performInterestPayment();
                break;
            case 10:
                performSelectAccount();
                break;
        }
    }

    public void performDeposit() {
        BankAccount userAccount = user.getActiveAccount();

        double depositAmount = -1;
        while (depositAmount < 0) {
            System.out.print("How much would you like to deposit: ");
            depositAmount = keyboardInput.nextInt();
        }
        userAccount.deposit(depositAmount);
    }

    public void performFeeCollection() {
        BankAccount userAccount = user.getActiveAccount();

        System.out.print("Enter the fee amount: ");

        if (!keyboardInput.hasNextDouble()) {
            keyboardInput.next();
            System.out.println("Please enter a number.");
            return;
        }

        double amount = keyboardInput.nextDouble();

        try {
            userAccount.collectFee(amount);
            System.out.printf("Fee collected. Balance: $%.2f%n",
                    userAccount.getBalance());
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    public void performInterestPayment() {
        BankAccount userAccount = user.getActiveAccount();

        System.out.print("Enter the interest payment amount: ");

        if (!keyboardInput.hasNextDouble()) {
            keyboardInput.next();
            System.out.println("Please enter a number.");
            return;
        }

        double amount = keyboardInput.nextDouble();

        try {
            userAccount.addInterest(amount);
            System.out.printf("Interest added. Balance: $%.2f%n",
                    userAccount.getBalance());
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    public void performTransfer() {
        BankAccount userAccount = user.getActiveAccount();

        if (user.getAccountNumber() < 2) {
            System.out.println("Error: You need at least two accounts to make a transfer.");
            return;
        }

        double transferAmount = -1;
        while (transferAmount < 0) {
            System.out.print("How much would you like to transfer: ");
            transferAmount = keyboardInput.nextDouble();
        }

        displayOpenAccounts();
        System.out.println("Choose the destination account number:");

        int selection = getUserSelection(user.getAccountNumber());
        BankAccount destinationAccount = user.getAccount(selection - 1);

        if (destinationAccount == userAccount) {
            System.out.println("Cannot transfer to the active account.");
            return;
        }

        try {
            userAccount.transfer(transferAmount, destinationAccount);
            System.out.println("Transfer successful. Your new balance: $" + userAccount.getBalance());
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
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

    private BankAccount selectAccount() {
        System.out.println("Choose an account from 1 to " + user.getAccountNumber());

        int selection = getUserSelection(user.getAccountNumber());
        return user.getAccount(selection - 1);
    }

    public void displayBalance() {
        BankAccount selectedAccount = selectAccount();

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

    private void displayOpenAccounts() {
        BankAccount activeAccount = user.getActiveAccount();

        if (activeAccount == null) {
            System.out.println("No open accounts.");
            return;
        }

        for (int i = 0; i < user.getAccountNumber(); i++) {
            BankAccount account = user.getAccount(i);

            if (!account.isClosed()) {
                String label = "Account " + (i + 1);

                if (account == activeAccount) {
                    label += " (active)";
                }

                System.out.println(label);
            }
        }
    }

    private void displayActiveAccount() {
        BankAccount activeAccount = user.getActiveAccount();

        if (activeAccount == null) {
            System.out.println("Active account: None");
            return;
        }

        for (int i = 0; i < user.getAccountNumber(); i++) {
            BankAccount account = user.getAccount(i);

            if (account == activeAccount) {
                System.out.println("Active account: " + (i + 1));
                return;
            }
        }
    }

    public void performSelectAccount() {
        displayOpenAccounts();

        BankAccount activeAccount = user.getActiveAccount();

        if (activeAccount == null) {
            return;
        }

        System.out.println("Choose an account number:");
        int selection = getUserSelection(user.getAccountNumber());
        BankAccount selectedAccount = user.getAccount(selection - 1);

        try {
            user.setActiveAccount(selectedAccount);
            System.out.println("Active account updated.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    public void run() {
        int selection = -1;
        while (selection != EXIT_SELECTION) {
            displayOptions();
            selection = getUserSelection(MAX_SELECTION);
            processInput(selection);
        }
    }

    public static void main(String[] args) {
        MainMenu bankApp = new MainMenu();
        bankApp.run();
    }

}