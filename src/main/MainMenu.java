package main;

import java.util.List;
import java.util.Scanner;

public class MainMenu {

    private static final int EXIT_SELECTION = 10;
    private static final int LOGOUT_SELECTION = 11;
    private static final int MAX_SELECTION = 11;

    private final LoginService loginService;
    private final Scanner keyboardInput;

    private BankUser user;
    private BankAccount userAccount;

    public MainMenu() {
        this.loginService = new LoginService();
        this.keyboardInput = new Scanner(System.in);
    }

    public void displayOptions() {
        System.out.println("\nWelcome to the 237 Bank App!");
        System.out.println("1. Make a deposit");
        System.out.println("2. Make a withdrawal");
        System.out.println("3. Check account balance");
        System.out.println("4. View transaction history");
        System.out.println("5. Create an additional account");
        System.out.println("6. Close an existing account");
        System.out.println("7. Transfer money");
        System.out.println("8. Collect an account fee (administrator)");
        System.out.println("9. Add an interest payment (administrator)");
        System.out.println("10. Exit the app");
        System.out.println("11. Log out");
    }

    public int getUserSelection(int max) {
        while (true) {
            System.out.print("Please make a selection: ");

            if (!keyboardInput.hasNextInt()) {
                keyboardInput.next();
                System.out.println("Please enter a whole number.");
                continue;
            }

            int selection = keyboardInput.nextInt();

            if (selection >= 1 && selection <= max) {
                return selection;
            }

            System.out.println("Please choose a number from 1 to " + max + ".");
        }
    }

    public void processInput(int selection) {
        try {
            requireLogin();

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
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            String message = e.getMessage();
            System.out.println(message == null
                    ? "That transaction could not be completed."
                    : message);
        }
    }

    private void requireLogin() {
        BankUser loggedInUser = loginService.getCurrentUser();

        if (user != loggedInUser) {
            throw new IllegalStateException("Please log in again.");
        }
    }

    private double readAmount(String prompt) {
        while (true) {
            System.out.print(prompt);

            if (!keyboardInput.hasNextDouble()) {
                keyboardInput.next();
                System.out.println("Please enter a number.");
                continue;
            }

            double amount = keyboardInput.nextDouble();

            if (Double.isFinite(amount) && amount > 0) {
                return amount;
            }

            System.out.println("Please enter a positive, finite amount.");
        }
    }

    public void performDeposit() {
        requireLogin();

        double amount = readAmount("How much would you like to deposit: ");
        userAccount.deposit(amount);

        System.out.printf("Deposit successful. Balance: $%.2f%n",
                userAccount.getBalance());
    }

    public void performWithdrawal() {
        requireLogin();

        double amount = readAmount("How much would you like to withdraw: ");
        userAccount.withdraw(amount);

        System.out.printf("Withdrawal successful. Balance: $%.2f%n",
                userAccount.getBalance());
    }

    public void displayBalance() {
        requireLogin();

        BankAccount selectedAccount = selectAccount();
        System.out.printf("Current balance: $%.2f%n",
                selectedAccount.getBalance());
    }

    public void viewTransactionHistory() {
        requireLogin();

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

    public void performCreateAccount() {
        requireLogin();

        user.createAccount();

        System.out.println("Account created successfully!");
        System.out.println("You now have "
                + user.getAccountNumber() + " accounts.");
    }

    public void performCloseAccount() {
        requireLogin();

        userAccount.close();
        System.out.println("Account successfully closed.");
    }

    public void performTransfer() {
        requireLogin();

        if (user.getAccountNumber() < 2) {
            System.out.println(
                    "You need at least two accounts to make a transfer.");
            return;
        }

        double amount = readAmount("How much would you like to transfer: ");

        System.out.println("Choose the destination account.");
        BankAccount destination = selectAccount();

        if (destination == userAccount) {
            System.out.println("Cannot transfer to the same active account.");
            return;
        }

        // Check before calling transfer, which deducts money before depositing.
        if (destination.isClosed()) {
            System.out.println("Cannot transfer into a closed account.");
            return;
        }

        userAccount.transfer(amount, destination);

        System.out.printf("Transfer successful. Balance: $%.2f%n",
                userAccount.getBalance());
    }

    public void performFeeCollection() {
        requireLogin();

        double amount = readAmount("Enter the fee amount: ");
        userAccount.collectFee(amount);

        System.out.printf("Fee collected. Balance: $%.2f%n",
                userAccount.getBalance());
    }

    public void performInterestPayment() {
        requireLogin();

        double amount = readAmount("Enter the interest payment amount: ");
        userAccount.addInterest(amount);

        System.out.printf("Interest added. Balance: $%.2f%n",
                userAccount.getBalance());
    }

    private BankAccount selectAccount() {
        requireLogin();

        System.out.println(
                "Choose an account from 1 to " + user.getAccountNumber());

        int selection = getUserSelection(user.getAccountNumber());

        // Look up accounts only within the logged-in customer's list.
        return user.getAccount(selection - 1);
    }

    private void performRegistration() {
        System.out.print("Choose a username: ");
        String username = keyboardInput.next();

        System.out.print("Choose a password: ");
        String password = keyboardInput.next();

        try {
            loginService.registerUser(username, password);
            System.out.println("Customer registered. You can now log in.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void performLogin() {
        loginService.logout();
        user = null;
        userAccount = null;

        System.out.print("Username: ");
        String username = keyboardInput.next();

        System.out.print("Password: ");
        String password = keyboardInput.next();

        if (loginService.login(username, password)) {
            user = loginService.getCurrentUser();
            userAccount = user.getAccount(0);
            System.out.println("Login successful.");
        } else {
            System.out.println("Invalid username or password.");
        }
    }

    private void performLogout() {
        loginService.logout();
        user = null;
        userAccount = null;

        System.out.println("You have logged out.");
    }

    public void run() {
        while (true) {
            if (user == null) {
                System.out.println("\nWelcome to the 237 Bank App!");
                System.out.println("1. Log in");
                System.out.println("2. Register a customer");
                System.out.println("3. Exit");

                int selection = getUserSelection(3);

                switch (selection) {
                    case 1:
                        performLogin();
                        break;
                    case 2:
                        performRegistration();
                        break;
                    case 3:
                        return;
                }
            } else {
                displayOptions();
                int selection = getUserSelection(MAX_SELECTION);

                if (selection == EXIT_SELECTION) {
                    performLogout();
                    return;
                }

                if (selection == LOGOUT_SELECTION) {
                    performLogout();
                } else {
                    processInput(selection);
                }
            }
        }
    }

    public static void main(String[] args) {
        MainMenu bankApp = new MainMenu();
        bankApp.run();
    }
}
