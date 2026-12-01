package main;

import java.util.List;
import java.util.Scanner;

public class MainMenu {

private static final int EXIT_SELECTION = 12;
private static final int MAX_SELECTION = 12;
    

    private Bank bank;
    private BankUser user;
    private Scanner keyboardInput;

    public MainMenu() {
        this.bank = new Bank();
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
      int logoutSelection = getLogoutSelection();

       if (selection == logoutSelection) {
          return;
        }

        if (selection == logoutSelection - 2) {
          performSelectAccount();
          return;
         }

        if (selection == logoutSelection - 1) {
          performRenameAccount();
          return;
        }

        BankAccount account = user.getActiveAccount();

        boolean requiresActiveAccount = selection == 1 || selection == 2
            || selection == 4 || selection == 6 || selection == 7;

         if (account == null && requiresActiveAccount) {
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
                if (user.isAdmin()) {
                    performFeeCollection();
                }
                break;
            case 9:
                if (user.isAdmin()) {
                    performInterestPayment();
                }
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
        BankAccount targetAccount = selectCustomerAccount();
        if (targetAccount == null) {
            return;
        }

        System.out.print("Enter the fee amount: ");

        if (!keyboardInput.hasNextDouble()) {
            keyboardInput.next();
            System.out.println("Please enter a number.");
            return;
        }

        double amount = keyboardInput.nextDouble();

        try {
            targetAccount.collectFee(amount);
            System.out.printf("Fee collected. Balance: $%.2f%n",
                    targetAccount.getBalance());
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    public void performInterestPayment() {
        BankAccount targetAccount = selectCustomerAccount();
        if (targetAccount == null) {
            return;
        }

        System.out.print("Enter the interest payment amount: ");

        if (!keyboardInput.hasNextDouble()) {
            keyboardInput.next();
            System.out.println("Please enter a number.");
            return;
        }

        double amount = keyboardInput.nextDouble();

        try {
            targetAccount.addInterest(amount);
            System.out.printf("Interest added. Balance: $%.2f%n",
                    targetAccount.getBalance());
        } catch (IllegalArgumentException | IllegalStateException e) {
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
        for (int i = 0; i < user.getAccountNumber(); i++) {
            BankAccount account = user.getAccount(i);
            System.out.println(getAccountLabel(account, i));
        }

        System.out.println("Choose an account number:");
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

private String getAccountLabel(BankAccount account, int index) {
    String label = "Account " + (index + 1);
    String nickname = account.getNickname();

    if (!nickname.isEmpty()) {
        label += " (" + nickname + ")";
    }

    return label;
}

public void performRenameAccount() {
    BankAccount account = selectAccount();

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

private void displayOpenAccounts() {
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

private void displayActiveAccount() {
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

    private BankAccount selectCustomerAccount() {
        System.out.print("Enter customer username: ");
        String targetUsername = keyboardInput.next();
        BankUser targetUser = bank.getUser(targetUsername);

        if (targetUser == null) {
            System.out.println("Error: Customer not found.");
            return null;
        }

        System.out.println("Choose an account from 1 to " + targetUser.getAccountNumber());
        int selection = getUserSelection(targetUser.getAccountNumber());
        return targetUser.getAccount(selection - 1);
    }

    public void run() {
        boolean running = true;
        while (running) {
            System.out.println("\n=== Welcome to the 237 Bank App ===");
            System.out.println("1. Log in");
            System.out.println("2. Register a new customer");
            System.out.println("3. Exit the app");

            int authChoice = getUserSelection(3);

            if (authChoice == 1) {
                if (handleLogin()) {
                    runBankingMenu();
                }
            } else if (authChoice == 2) {
                handleRegister();
            } else if (authChoice == 3) {
                running = false;
                System.out.println("Goodbye!");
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