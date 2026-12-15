package main;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.time.LocalDate;

public class BankAccount {

    private double balance;
    private boolean isClosed;
    private List<Transaction> transactions;
    private String nickname = "";
    private boolean isFrozen;
    private final AccountSettings settings = new AccountSettings();

    public BankAccount() {
        this.balance = 0;
        this.transactions = new ArrayList<>();
    }

    public void deposit(double amount) {
        if (this.isClosed) {
            throw new IllegalStateException("Cannot deposit into a closed account.");
        }
        if (Double.isFinite(amount) && amount > 0) {
            this.balance += amount;
            transactions.add(new Transaction("Deposit", amount));
        } else {
            throw new IllegalArgumentException();
        }
    }

    public void addInterest(double amount) {
        if (this.isClosed) {
            throw new IllegalStateException("Account is closed.");
        }
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException(
                    "Interest must be a positive, finite amount.");
        }

        balance += amount;
        transactions.add(new Transaction("Interest", amount));
    }

    public void withdraw(double amount) {
        if (this.isClosed) {
            throw new IllegalStateException("Cannot withdraw from a closed account.");
        }
        if (this.isFrozen) {
            throw new IllegalStateException("Cannot withdraw from a frozen account.");
        }
        if (amount > 0 && amount <= this.balance) {
            this.balance -= amount;
            transactions.add(new Transaction("Withdrawal", amount));
        } else {
            throw new IllegalArgumentException();
        }
    }

    public void collectFee(double amount) {
        if (this.isClosed) {
            throw new IllegalStateException("Account is closed.");
        }
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException(
                    "Fee must be a positive, finite amount.");
        }

        if (amount > balance) {
            throw new IllegalArgumentException(
                    "Insufficient funds to collect this fee.");
        }

        balance -= amount;
        transactions.add(new Transaction("Fee", amount));
    }

    public double getBalance() {
        return this.balance;
    }

    public void transfer(double amount, BankAccount destination) {
        validateTransfer(amount, destination);

        this.balance -= amount;
        destination.balance += amount;

        this.transactions.add(new Transaction("Outgoing Transfer", amount));
        destination.transactions.add(new Transaction("Incoming Transfer", amount));
    }

    private void validateTransfer(double amount, BankAccount destination) {
        if (this.isClosed) {
            throw new IllegalStateException("Cannot transfer from a closed account.");
        }
        if (this.isFrozen) {
            throw new IllegalStateException("Cannot transfer from a frozen account.");
        }
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Transfer amount must be positive and finite.");
        }
        validateTransferDestination(destination);
        if (amount > this.balance) {
            throw new IllegalArgumentException("Insufficient funds for transfer.");
        }
    }

    private void validateTransferDestination(BankAccount destination) {
        if (destination == null || destination.isClosed()) {
            throw new IllegalArgumentException("Destination account is invalid or closed.");
        }
        if (destination == this) {
            throw new IllegalArgumentException("Cannot transfer to the same account.");
        }
    }

    public void freeze() {
        if (this.isClosed) {
            throw new IllegalStateException("Cannot freeze a closed account.");
        }
        this.isFrozen = true;
    }

    public void unfreeze() {
        this.isFrozen = false;
    }

    public boolean isFrozen() {
        return this.isFrozen;
    }

    public void close() {
        this.isClosed = true;
    }

    public boolean isClosed() {
        return this.isClosed;
    }

    public List<Transaction> getTransactionHistory() {
        return Collections.unmodifiableList(transactions);
    }

    public List<Transaction> getTransactionsByDate(LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                "Start date cannot be after end date.");
            }
            List<Transaction> filtered = new ArrayList<>();

            for (Transaction transaction : transactions) {
                LocalDate transactionDate = 
                    transaction.getTimestamp().toLocalDate();

                    if (!transactionDate.isBefore(startDate)
                        && !transactionDate.isAfter(endDate)) {
                    filtered.add(transaction);
                }
            }

            return Collections.unmodifiableList(filtered);
    }
    
    
    public List<Transaction> getRecentTransactions() {
        List<Transaction> recent = new ArrayList<>();

        for (int i = transactions.size() - 1; i >= 0 && recent.size() < 5; i--) {
            recent.add(transactions.get(i));
        }

        return Collections.unmodifiableList(recent);
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        if (nickname == null || nickname.trim().isEmpty()) {
            throw new IllegalArgumentException("Nickname cannot be blank.");
        }

        this.nickname = nickname.trim();
    }

    public AccountSettings getSettings() {
        return settings;
    }
}
