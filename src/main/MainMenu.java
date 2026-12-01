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
        configureAdministrator();
    }

    private void configureAdministrator() {
        String username = System.getenv("BANK_ADMIN_USERNAME");
        String password = System.getenv("BANK_ADMIN_PASSWORD");

        // Customer functionality remains available without admin configuration.
        if (username == null && password == null) {
            return;
        }

        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {
            throw new IllegalStateException(
                    "Both administrator credentials must be configured.");
        }

        loginService.registerAdministrator(username, password);
    }

    public void displayOptions() {
        requireLogin();

        if (loginService.isAdministrator()) {
            System.out.println("\nAdministrator Menu");
            System.out.println("1. Collect a customer account fee");
            System.out.println("2. Add a customer interest payment");
        } else {
            System.out.println("\nCustomer Menu");
            System.out.println("1. Make a deposit");
            System.out.println("2. Make a withdrawal");
            System.out.println("3. Check account balance");
            System.out.println("4. View transaction history");
            System.out.println("5. Create an additional account");
            System.out.println("6. Close an existing account");
            System.out.println("7. Transfer money");
        }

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

            if (loginService.isAdministrator()) {
                processAdministratorInput(selection);
            } else {
                processCustomerInput(selection);
            }
        } catch (IllegalArgumentException | IllegalStateException
                | SecurityException e) {
            String message = e.getMessage();
            System.out.println(message == null
                    ? "That transaction could not be completed."
                    : message);
        }
    }

    private void processAdministratorInput(int selection) {
        loginService.requireAdministrator();

        switch (selection) {
            case 1:
                performFeeCollection();
                break;
            case 2:
                performInterestPayment();
                break;
            default:
                System.out.println("Please choose an option shown in the menu.");
        }
    }

    private void processCustomerInput(int selection) {
        requireCustomer();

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
            default:
                System.out.println("Please choose an option shown in the menu.");
        }
    }

    private void requireLogin() {
        BankUser loggedInUser = loginService.getCurrentUser();

        if (user != loggedInUser) {
            throw new IllegalStateException("Please log in again.");
        }
    }

    private void requireCustomer() {
        requireLogin();

        if (loginService.isAdministrator()) {
            throw new SecurityException(
                    "This operation requires a customer login.");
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
        requireCustomer();

        double amount = readAmount("How much would you like to deposit: ");
        userAccount.deposit(amount);

        System.out.printf("Deposit successful. Balance: $%.2f%n",
                userAccount.getBalance());
    }

    public void performWithdrawal() {
        requireCustomer();

        double amount = readAmount("How much would you like to withdraw: ");
        userAccount.withdraw(amount);

        System.out.printf("Withdrawal successful. Balance: $%.2f%n",
                userAccount.getBalance());
    }

    public void displayBalance() {
        requireCustomer();

        BankAccount selectedAccount = selectAccount();
        System.out.printf("Current balance: $%.2f%n",
                selectedAccount.getBalance());
    }

    public void viewTransactionHistory() {
        requireCustomer();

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
        requireCustomer();

        user.createAccount();

        System.out.println("Account created successfully!");
        System.out.println("You now have "
                + user.getAccountNumber() + " accounts.");
    }

    public void performCloseAccount() {
        requireCustomer();

        userAccount.close();
        System.out.println("Account successfully closed.");
    }

    public void performTransfer() {
        requireCustomer();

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
        loginService.requireAdministrator();

        BankAccount selectedAccount = selectCustomerAccount();
        double amount = readAmount("Enter the fee amount: ");

        selectedAccount.collectFee(amount);

        System.out.printf("Fee collected. Customer balance: $%.2f%n",
                selectedAccount.getBalance());
    }

    public void performInterestPayment() {
        requireLogin();
        loginService.requireAdministrator();

        BankAccount selectedAccount = selectCustomerAccount();
        double amount = readAmount("Enter the interest payment amount: ");

        selectedAccount.addInterest(amount);

        System.out.printf("Interest added. Customer balance: $%.2f%n",
                selectedAccount.getBalance());
    }

    private BankAccount selectAccount() {
        requireCustomer();

        System.out.println(
                "Choose an account from 1 to " + user.getAccountNumber());

        int selection = getUserSelection(user.getAccountNumber());
        return user.getAccount(selection - 1);
    }

    private BankAccount selectCustomerAccount() {
        requireLogin();
        loginService.requireAdministrator();

        System.out.print("Enter the customer's username: ");
        String username = keyboardInput.next();

        BankUser customer
                = loginService.getCustomerForAdministration(username);

        System.out.println(
                "Choose an account from 1 to " + customer.getAccountNumber());

        int selection = getUserSelection(customer.getAccountNumber());
        return customer.getAccount(selection - 1);
    }

    private void performRegistration() {
        System.out.print("Choose a username: ");
        String username = keyboardInput.next();

        System.out.print("Choose a password: ");
        String password = keyboardInput.next();

        try {
            // Public registration can only create customers.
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

            if (!loginService.isAdministrator()) {
                userAccount = user.getAccount(0);
            }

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
