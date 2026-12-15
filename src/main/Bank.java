package main;

import java.util.HashMap;
import java.util.Map;

public class Bank {
    private Map<String, BankUser> users;

    public Bank() {
        this.users = new HashMap<>();
        this.users.put("admin", new BankUser("admin", "admin123", true));
    }

    public BankUser getUser(String username) {
        return users.get(username);
    }

    public BankUser register(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        if (users.containsKey(username)) {
            throw new IllegalArgumentException("Username already exists.");
        }

        BankUser newUser = new BankUser(username, password);
        users.put(username, newUser);
        return newUser;
    }

    public BankUser login(String username, String password) {
        BankUser user = users.get(username);
        if (user == null || !user.checkPassword(password)) {
            throw new IllegalArgumentException("Invalid username or password.");
        }
        return user;
    }

    public Map<String, BankUser> getUsers() {
        return users;
    }

    public void transferToUser(BankUser sender, String recipientUsername, double amount) {
        if (sender == null || sender.getActiveAccount() == null) {
            throw new IllegalStateException("Sender has no open active account.");
        }
        if (recipientUsername == null || recipientUsername.equals(sender.getUsername())) {
            throw new IllegalArgumentException("Cannot transfer to your own username. Use internal transfer instead.");
        }

        BankUser recipient = users.get(recipientUsername);
        if (recipient == null) {
            throw new IllegalArgumentException("Recipient user not found.");
        }

        BankAccount recipientAccount = recipient.getActiveAccount();
        if (recipientAccount == null) {
            throw new IllegalStateException("Recipient has no open accounts.");
        }

        sender.getActiveAccount().transfer(amount, recipientAccount);
    }
}