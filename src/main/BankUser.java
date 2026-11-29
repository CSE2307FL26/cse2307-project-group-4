package main;

import java.util.ArrayList;
import java.util.List;

public class BankUser {
    private List<BankAccount> accounts;
    private BankAccount activeAccount;

    public BankUser() {
        accounts = new ArrayList<>();
        accounts.add(new BankAccount());
        activeAccount = accounts.get(0);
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
