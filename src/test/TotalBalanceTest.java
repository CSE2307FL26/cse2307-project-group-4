package test;

import main.BankAccount;
import main.BankUser;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class TotalBalanceTest {

    @Test
    public void testInitialTotalBalance() {
        BankUser user = new BankUser();

        assertEquals(0, user.getTotalBalance(), 0.001);
    }

    @Test
    public void testSingleAccountBalance() {
        BankUser user = new BankUser();
        user.getAccount(0).deposit(100);

        assertEquals(100, user.getTotalBalance(), 0.001);
    }

    @Test
    public void testMultipleAccountBalances() {
        BankUser user = new BankUser();

        user.getAccount(0).deposit(100);
        user.createAccount().deposit(250);
        user.createAccount().deposit(50);

        assertEquals(400, user.getTotalBalance(), 0.001);
    }

    @Test
    public void testClosedAccountExcluded() {
        BankUser user = new BankUser();

        BankAccount first = user.getAccount(0);
        BankAccount second = user.createAccount();

        first.deposit(100);
        second.deposit(250);

        second.close();

        assertEquals(100, user.getTotalBalance(), 0.001);
    }

    @Test
    public void testAllAccountsClosed() {
        BankUser user = new BankUser();

        BankAccount first = user.getAccount(0);
        BankAccount second = user.createAccount();

        first.deposit(100);
        second.deposit(200);

        first.close();
        second.close();

        assertEquals(0, user.getTotalBalance(), 0.001);
    }

    @Test
    public void testOtherCustomersAccountsExcluded() {
        BankUser alice = new BankUser("alice", "alicePassword");
        BankUser bob = new BankUser("bob", "bobPassword");

        alice.getAccount(0).deposit(100);
        alice.createAccount().deposit(200);

        bob.getAccount(0).deposit(500);

        assertEquals(300, alice.getTotalBalance(), 0.001);
        assertEquals(500, bob.getTotalBalance(), 0.001);
    }

    @Test
    public void testTotalAfterWithdrawal() {
        BankUser user = new BankUser();

        user.getAccount(0).deposit(100);
        user.createAccount().deposit(200);

        user.getAccount(0).withdraw(50);

        assertEquals(250, user.getTotalBalance(), 0.001);
    }

    @Test
    public void testTransferDoesNotChangeTotalBalance() {
        BankUser user = new BankUser();

        BankAccount first = user.getAccount(0);
        BankAccount second = user.createAccount();

        first.deposit(100);
        second.deposit(200);

        first.transfer(50, second);

        assertEquals(300, user.getTotalBalance(), 0.001);
    }

    @Test
    public void testDecimalBalances() {
        BankUser user = new BankUser();

        user.getAccount(0).deposit(100.25);
        user.createAccount().deposit(50.75);

        assertEquals(151.00, user.getTotalBalance(), 0.001);
    }

    @Test
    public void testChangingActiveAccountDoesNotChangeTotal() {
        BankUser user = new BankUser();

        BankAccount first = user.getAccount(0);
        BankAccount second = user.createAccount();

        first.deposit(100);
        second.deposit(200);

        user.setActiveAccount(second);

        assertEquals(300, user.getTotalBalance(), 0.001);
    }
}