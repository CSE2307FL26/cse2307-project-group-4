
package test;

import main.BankAccount;
import main.Transaction;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import java.util.List;

public class FeesInterestHistoryTest {

    @Test
    public void testFeeRecorded() {
        BankAccount account = new BankAccount();
        account.deposit(100);
        account.collectFee(10);

        List<Transaction> history = account.getTransactionHistory();

        assertEquals(2, history.size());
        assertEquals("Fee", history.get(1).getType());
        assertEquals(10.0, history.get(1).getAmount(), 0.01);
        assertEquals(90.0, account.getBalance(), 0.01);
    }

    @Test
    public void testInterestRecorded() {
        BankAccount account = new BankAccount();
        account.addInterest(5);

        List<Transaction> history = account.getTransactionHistory();

        assertEquals(1, history.size());
        assertEquals("Interest", history.get(0).getType());
        assertEquals(5.0, history.get(0).getAmount(), 0.01);
        assertEquals(5.0, account.getBalance(), 0.01);
    }

    @Test
    public void testFailedFeeNotRecorded() {
        BankAccount account = new BankAccount();

        assertThrows(IllegalArgumentException.class,
                () -> account.collectFee(50));

        assertTrue(account.getTransactionHistory().isEmpty());
    }

    @Test
    public void testInvalidInterestNotRecorded() {
        BankAccount account = new BankAccount();

        assertThrows(IllegalArgumentException.class,
                () -> account.addInterest(-5));

        assertTrue(account.getTransactionHistory().isEmpty());
    }

    @Test
    public void testClosedAccountCannotReceiveInterest() {
        BankAccount account = new BankAccount();
        account.close();

        assertThrows(IllegalStateException.class,
                () -> account.addInterest(10));

        assertTrue(account.getTransactionHistory().isEmpty());
    }

    @Test
    public void testAccountsHaveSeparateHistories() {
        BankAccount first = new BankAccount();
        BankAccount second = new BankAccount();

        first.addInterest(10);

        assertEquals(1, first.getTransactionHistory().size());
        assertTrue(second.getTransactionHistory().isEmpty());
    }
}
