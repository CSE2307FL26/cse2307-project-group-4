package main;

public class AccountSettings {
    private Double lowBalanceThreshold;
    private double savingsGoal;

    public void setLowBalanceThreshold(double threshold) {
        if (!Double.isFinite(threshold) || threshold < 0) {
            throw new IllegalArgumentException(
                    "Low-balance threshold must be zero or greater.");
        }
        lowBalanceThreshold = threshold;
    }

    public void disableLowBalanceAlert() {
        lowBalanceThreshold = null;
    }

    public boolean isLowBalance(double balance) {
        return lowBalanceThreshold != null && balance < lowBalanceThreshold;
    }

    public double getSavingsGoal() {
        return savingsGoal;
    }

    public void setSavingsGoal(double amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException(
                    "Savings goal must be a positive, finite amount.");
        }
        savingsGoal = amount;
    }

    public double getSavingsGoalProgressPercent(double balance) {
        if (savingsGoal == 0.0) {
            return 0.0;
        }
        return (balance / savingsGoal) * 100.0;
    }
}