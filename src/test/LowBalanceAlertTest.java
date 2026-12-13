package test;

import main.BankAccount;
import main.BankUser;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class LowBalanceAlertTest {

    @Test
    public void testNoAlertByDefault() {
        BankAccount account = new BankAccount();

        assertFalse(account.isLowBalance());
    }

    @Test
    public void testBalanceBelowThreshold() {
        BankAccount account = new BankAccount();
        account.deposit(40);
        account.setLowBalanceThreshold(50);

        assertTrue(account.isLowBalance());
    }

    @Test
    public void testBalanceAboveThreshold() {
        BankAccount account = new BankAccount();
        account.deposit(100);
        account.setLowBalanceThreshold(50);

        assertFalse(account.isLowBalance());
    }

    @Test
    public void testBalanceEqualToThreshold() {
        BankAccount account = new BankAccount();
        account.deposit(50);
        account.setLowBalanceThreshold(50);

        assertFalse(account.isLowBalance());
    }

    @Test
    public void testUpdateThreshold() {
        BankAccount account = new BankAccount();
        account.deposit(75);
        account.setLowBalanceThreshold(50);

        assertFalse(account.isLowBalance());

        account.setLowBalanceThreshold(100);

        assertTrue(account.isLowBalance());
    }

    @Test
    public void testDisableAlert() {
        BankAccount account = new BankAccount();
        account.deposit(20);
        account.setLowBalanceThreshold(50);

        assertTrue(account.isLowBalance());

        account.disableLowBalanceAlert();

        assertFalse(account.isLowBalance());
    }

    @Test
    public void testNegativeThresholdRejected() {
        BankAccount account = new BankAccount();
        account.setLowBalanceThreshold(50);

        assertThrows(IllegalArgumentException.class,
                () -> account.setLowBalanceThreshold(-10));

        assertTrue(account.isLowBalance());
    }

    @Test
    public void testZeroThresholdAllowed() {
        BankAccount account = new BankAccount();

        assertDoesNotThrow(() -> account.setLowBalanceThreshold(0));

        assertFalse(account.isLowBalance());
    }

    @Test
    public void testWithdrawalTriggersAlert() {
        BankAccount account = new BankAccount();
        account.deposit(100);
        account.setLowBalanceThreshold(50);

        account.withdraw(60);

        assertTrue(account.isLowBalance());
    }

    @Test
    public void testDepositClearsAlert() {
        BankAccount account = new BankAccount();
        account.setLowBalanceThreshold(50);

        assertTrue(account.isLowBalance());

        account.deposit(100);

        assertFalse(account.isLowBalance());
    }

    @Test
    public void testTransferTriggersAlert() {
        BankAccount source = new BankAccount();
        BankAccount destination = new BankAccount();

        source.deposit(100);
        source.setLowBalanceThreshold(50);

        source.transfer(75, destination);

        assertTrue(source.isLowBalance());
        assertFalse(destination.isLowBalance());
    }

    @Test
    public void testAccountsHaveIndependentAlerts() {
        BankUser user = new BankUser();

        BankAccount first = user.getAccount(0);
        BankAccount second = user.createAccount();

        first.deposit(30);
        second.deposit(30);

        first.setLowBalanceThreshold(50);
        second.setLowBalanceThreshold(20);

        assertTrue(first.isLowBalance());
        assertFalse(second.isLowBalance());
    }
}