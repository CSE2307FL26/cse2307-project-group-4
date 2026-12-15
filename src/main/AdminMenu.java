package main;

import java.util.Scanner;
import java.util.function.IntUnaryOperator;

public class AdminMenu {

    private final Bank bank;
    private final Scanner keyboardInput;
    private final IntUnaryOperator readSelection;

    public AdminMenu(Bank bank, Scanner keyboardInput,
            IntUnaryOperator readSelection) {
        this.bank = bank;
        this.keyboardInput = keyboardInput;
        this.readSelection = readSelection;
    }

    public void performFeeCollection() {
        BankAccount account = selectCustomerAccount();

        if (account == null) {
            return;
        }

        Double amount = readAmount("Enter the fee amount: ");

        if (amount == null) {
            return;
        }

        try {
            account.collectFee(amount);

            System.out.printf(
                    "Fee collected. Balance: $%.2f%n",
                    account.getBalance());

            displayCustomerLowBalanceWarning(account);

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    public void performInterestPayment() {
        BankAccount account = selectCustomerAccount();

        if (account == null) {
            return;
        }

        Double amount = readAmount(
                "Enter the interest payment amount: ");

        if (amount == null) {
            return;
        }

        try {
            account.addInterest(amount);

            System.out.printf(
                    "Interest added. Balance: $%.2f%n",
                    account.getBalance());

            displayCustomerLowBalanceWarning(account);

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    private void displayCustomerLowBalanceWarning(BankAccount account) {
        if (account.isLowBalance()) {
            System.out.println(
                    "WARNING: Customer balance is below their low-balance threshold.");
        }
    }

    private Double readAmount(String prompt) {
        System.out.print(prompt);

        if (keyboardInput.hasNextDouble()) {
            return keyboardInput.nextDouble();
        }

        keyboardInput.next();
        System.out.println("Please enter a number.");
        return null;
    }

    private BankAccount selectCustomerAccount() {
        System.out.print("Enter customer username: ");

        BankUser customer = bank.getUser(keyboardInput.next());

        if (customer == null) {
            System.out.println("Error: Customer not found.");
            return null;
        }

        int count = customer.getAccountNumber();

        System.out.println("Choose an account from 1 to " + count);

        return customer.getAccount(readSelection.applyAsInt(count) - 1);
    }

    public void performFreezeAccount() {
        BankAccount account = selectCustomerAccount();
        if (account == null)
            return;

        try {
            account.freeze();
            System.out.println("Account has been frozen.");
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    public void performUnfreezeAccount() {
        BankAccount account = selectCustomerAccount();
        if (account == null)
            return;

        account.unfreeze();
        System.out.println("Account has been unfrozen.");
    }
}