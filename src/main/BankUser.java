package main;

import java.util.ArrayList;
import java.util.List;

public class BankUser {
    private String username;
    private String password;
    private boolean isAdmin;
    private List<BankAccount> accounts;
    private BankAccount activeAccount;

    public BankUser() {
        this("default", "", false);
    }

    public BankUser(String username, String password) {
        this(username, password, false);
    }

    public BankUser(String username, String password, boolean isAdmin) {
        this.username = username;
        this.password = password;
        this.isAdmin = isAdmin;
        this.accounts = new ArrayList<>();
        this.accounts.add(new BankAccount());
        this.activeAccount = accounts.get(0);
    }

    public boolean isAdmin() {
        return isAdmin;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public boolean checkPassword(String inputPassword) {
        return password.equals(inputPassword);
    }

    public void changePassword(String currentPassword, String newPassword) {
        if (!checkPassword(currentPassword)) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }

        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("New password cannot be blank.");
        }

        this.password = newPassword;
    }

    public BankAccount createAccount() {
        BankAccount newAccount = new BankAccount();
        accounts.add(newAccount);
        return newAccount;
    }

    public BankAccount getAccount(int index) {
        return accounts.get(index);
    }

    public int getAccountNumber() {
        return accounts.size();
    }

    public double getTotalBalance() {
        double total = 0;

        for (BankAccount account : accounts) {
            if (!account.isClosed()) {
                total += account.getBalance();
            }
        }

        return total;
    }

    public BankAccount getActiveAccount() {
        if (activeAccount != null && !activeAccount.isClosed()) {
            return activeAccount;
        }

        for (BankAccount account : accounts) {
            if (!account.isClosed()) {
                activeAccount = account;
                return activeAccount;
            }
        }

        activeAccount = null;
        return null;
    }

    public void setActiveAccount(BankAccount account) {
        if (!accounts.contains(account) || account.isClosed()) {
            throw new IllegalArgumentException(
                    "Choose an open account that you own.");
        }

        activeAccount = account;
    }
}