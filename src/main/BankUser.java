package main;
import java.util.ArrayList;
import java.util.List;

public class BankUser {
    private String username;
    private String password;
    private List<BankAccount> accounts;

    public BankUser() {
        this("default", "");
    }

    public BankUser(String username, String password) {
        this.username = username;
        this.password = password;
        this.accounts = new ArrayList<>();
        this.accounts.add(new BankAccount());
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public boolean checkPassword(String inputPassword) {
        return this.password.equals(inputPassword);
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
}
