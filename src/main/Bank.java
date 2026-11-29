package main;

import java.util.HashMap;
import java.util.Map;

public class Bank {
    private Map<String, BankUser> users;

    public Bank() {
        this.users = new HashMap<>();
    }

    public Bank(Map<String, BankUser> existingUsers) {
        this.users = existingUsers;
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
}