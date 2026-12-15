package test;

import main.BankAccount;
import main.BankUser;
import main.Transaction;
import java.util.List;
import java.time.LocalDate;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class BankAccountTest {

    @Test
    public void testDeposit() {
        BankAccount testAccount = new BankAccount();
        testAccount.deposit(50);
        assertEquals(50, testAccount.getBalance(), 0.01);
    }

    @Test
    public void testInvalidDeposit() {
        BankAccount testAccount = new BankAccount();
        try {
            testAccount.deposit(-50);
            fail();
        } catch (IllegalArgumentException e) {
            // do nothing, test passes
        }
    }

    @Test
    public void testInitialBalance() {
        BankAccount testAccount = new BankAccount();
        assertEquals(0, testAccount.getBalance(), 0.01);
    }

    @Test
    public void testMultipleDeposits() {
        BankAccount testAccount = new BankAccount();
        testAccount.deposit(50);
        testAccount.deposit(25);
        assertEquals(75, testAccount.getBalance(), 0.01);
    }

    @Test
    public void testWithdraw() {
        BankAccount testAccount = new BankAccount();
        testAccount.deposit(100);

        testAccount.withdraw(50);

        assertEquals(50, testAccount.getBalance(), 0.01);
    }

    @Test
    public void testInvalidWithdraw() {
        BankAccount testAccount = new BankAccount();
        testAccount.deposit(100);

        try {
            testAccount.withdraw(-50);
            fail();
        } catch (IllegalArgumentException e) {
            // do nothing, test passes
        }
    }

    @Test
    public void testAddInterest() {
        BankAccount account = new BankAccount();
        account.deposit(100);

        account.addInterest(2.50);

        assertEquals(102.50, account.getBalance(), 0.001);
    }

    @Test
    public void testAddInterestToZeroBalance() {
        BankAccount account = new BankAccount();

        account.addInterest(1.25);

        assertEquals(1.25, account.getBalance(), 0.001);
    }

    @Test
    public void testInvalidInterestAmounts() {
        BankAccount account = new BankAccount();
        account.deposit(100);

        double[] invalidAmounts = {
                0, -5, Double.NaN,
                Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY
        };

        for (double amount : invalidAmounts) {
            assertThrows(IllegalArgumentException.class,
                    () -> account.addInterest(amount));

            assertEquals(100, account.getBalance(), 0.001);
        }
    }

    @Test
    public void testCollectFee() {
        BankAccount account = new BankAccount();
        account.deposit(100);

        account.collectFee(12.50);

        assertEquals(87.50, account.getBalance(), 0.001);
    }

    @Test
    public void testCollectFeeEqualToBalance() {
        BankAccount account = new BankAccount();
        account.deposit(10);

        account.collectFee(10);

        assertEquals(0, account.getBalance(), 0.001);
    }

    @Test
    public void testFeeCannotExceedBalance() {
        BankAccount account = new BankAccount();
        account.deposit(10);

        assertThrows(IllegalArgumentException.class,
                () -> account.collectFee(10.01));

        assertEquals(10, account.getBalance(), 0.001);
    }

    @Test
    public void testInvalidFeeAmounts() {
        BankAccount account = new BankAccount();
        account.deposit(100);

        double[] invalidAmounts = {
                0, -5, Double.NaN,
                Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY
        };

        for (double amount : invalidAmounts) {
            assertThrows(IllegalArgumentException.class,
                    () -> account.collectFee(amount));

            assertEquals(100, account.getBalance(), 0.001);
        }
    }

    @Test
    public void testSuccessfulTransfer() {
        BankAccount sourceAccount = new BankAccount();
        BankAccount destinationAccount = new BankAccount();

        sourceAccount.deposit(100);
        sourceAccount.transfer(40, destinationAccount);

        assertEquals(60, sourceAccount.getBalance(), 0.01);
        assertEquals(40, destinationAccount.getBalance(), 0.01);
    }

    @Test
    public void testTransferInvalidAmount() {
        BankAccount sourceAccount = new BankAccount();
        BankAccount destinationAccount = new BankAccount();
        sourceAccount.deposit(100);

        try {
            sourceAccount.transfer(-20, destinationAccount);
            fail("Should throw an exception for negative transfer amounts");
        } catch (IllegalArgumentException e) {
            // test passes
        }
    }

    @Test
    public void testTransferInsufficientFunds() {
        BankAccount sourceAccount = new BankAccount();
        BankAccount destinationAccount = new BankAccount();
        sourceAccount.deposit(50);

        try {
            sourceAccount.transfer(100, destinationAccount);
            fail("Should throw an exception for transferring more than the balance");
        } catch (IllegalArgumentException e) {
            // test passes
        }
    }

    @Test
    public void testOverdraft() {
        BankAccount testAccount = new BankAccount();
        testAccount.deposit(100);

        try {
            testAccount.withdraw(150);
            fail();
        } catch (IllegalArgumentException e) {
            // do nothing, test passes
        }
    }

    @Test
    public void testCloseAccount() {
        BankAccount testAccount = new BankAccount();
        testAccount.close();
        assertTrue("Account should be marked as closed", testAccount.isClosed());
    }

    @Test
    public void testDepositOnClosedAccountThrowsException() {
        BankAccount testAccount = new BankAccount();
        testAccount.close();
        try {
            testAccount.deposit(50);
            fail("Should throw an exception when depositing into a closed account");
        } catch (IllegalStateException e) {
            // do nothing, test passes
        }
    }

    @Test
    public void testWithdrawFromClosedAccountThrowsException() {
        BankAccount testAccount = new BankAccount();
        testAccount.deposit(100);
        testAccount.close();

        try {
            // This assumes your teammate names the method "withdraw"
            testAccount.withdraw(50);
            fail("Should throw an exception when withdrawing from a closed account");
        } catch (IllegalStateException e) {
            // test passes
        }
    }

    @Test
    public void testTransferFromClosedAccount() {
        BankAccount sourceAccount = new BankAccount();
        BankAccount destinationAccount = new BankAccount();

        sourceAccount.deposit(100);
        sourceAccount.close();

        try {
            sourceAccount.transfer(50, destinationAccount);
            fail("Should throw an exception when transferring from a closed account");
        } catch (IllegalStateException e) {
            // test passes
        }
    }

    @Test
    public void testCollectFeeFromClosedAccountThrowsException() {
        BankAccount testAccount = new BankAccount();
        testAccount.deposit(100);
        testAccount.close();

        try {
            testAccount.collectFee(10);
            fail("Should throw an exception when collecting a fee from a closed account");
        } catch (IllegalStateException e) {
            // test passes
        }
    }

    @Test
    public void testAddInterestToClosedAccountThrowsException() {
        BankAccount testAccount = new BankAccount();
        testAccount.deposit(100);
        testAccount.close();

        try {
            testAccount.addInterest(5.0);
            fail("Should throw an exception when adding interest to a closed account");
        } catch (IllegalStateException e) {
            // test passes
        }
    }

    @Test
    public void testAccountStartsWithoutNickname() {
        BankAccount account = new BankAccount();

        assertEquals("", account.getNickname());
    }

    @Test
    public void testSetNickname() {
        BankAccount account = new BankAccount();

        account.setNickname("Vacation Fund");

        assertEquals("Vacation Fund", account.getNickname());
    }

    @Test
    public void testChangeNickname() {
        BankAccount account = new BankAccount();
        account.setNickname("Savings");

        account.setNickname("Bills");

        assertEquals("Bills", account.getNickname());
    }

    @Test
    public void testRejectBlankNickname() {
        BankAccount account = new BankAccount();

        assertThrows(IllegalArgumentException.class,
                () -> account.setNickname("   "));
    }

    @Test
    public void testRejectNullNickname() {
        BankAccount account = new BankAccount();

        assertThrows(IllegalArgumentException.class,
                () -> account.setNickname(null));
    }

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

    @Test
    public void testDepositTransaction() {
        BankAccount account = new BankAccount();
        account.deposit(50);

        List<Transaction> history = account.getTransactionHistory();

        assertEquals(1, history.size());
        assertEquals("Deposit", history.get(0).getType());
        assertEquals(50.0, history.get(0).getAmount(), 0.01);
        assertNotNull(history.get(0).getTimestamp());
    }

    @Test
    public void testMultipleDepositsAreRecorded() {
        BankAccount account = new BankAccount();

        account.deposit(200);
        account.deposit(50);
        List<Transaction> history = account.getTransactionHistory();

        assertEquals(2, history.size());
        assertEquals(200.0, history.get(0).getAmount(), 0.01);
        assertEquals(50.0, history.get(1).getAmount(), 0.01);
    }

    @Test
    public void testAccountsHaveSeperateHistory() {
        BankAccount AccountOne = new BankAccount();
        BankAccount AccountTwo = new BankAccount();

        AccountOne.deposit(25);

        assertEquals(1, AccountOne.getTransactionHistory().size());
        assertTrue(AccountTwo.getTransactionHistory().isEmpty());
    }

    @Test
    public void testWithdrawalTransaction() {
        BankAccount account = new BankAccount();
        account.deposit(100);

        account.withdraw(40);

        List<Transaction> history = account.getTransactionHistory();

        assertEquals(2, history.size());
        assertEquals("Withdrawal", history.get(1).getType());
        assertEquals(40.0, history.get(1).getAmount(), 0.01);
    }

    @Test
    public void testSuccessfulTransferHistory() {
        BankAccount sender = new BankAccount();
        BankAccount receiver = new BankAccount();

        sender.deposit(200);
        sender.transfer(50, receiver);

        List<Transaction> senderHistory = sender.getTransactionHistory();

        List<Transaction> receiverHistory = receiver.getTransactionHistory();

        assertEquals(2, senderHistory.size());
        assertEquals("Outgoing Transfer",
                senderHistory.get(1).getType());
        assertEquals(50.0,
                senderHistory.get(1).getAmount(), 0.01);

        assertEquals(1, receiverHistory.size());
        assertEquals("Incoming Transfer",
                receiverHistory.get(0).getType());
        assertEquals(50.0,
                receiverHistory.get(0).getAmount(), 0.01);

        assertEquals(150.0, sender.getBalance(), 0.01);
        assertEquals(50.0, receiver.getBalance(), 0.01);
    }

    @Test
    public void testFailedTransferNotRecorded() {
        BankAccount sender = new BankAccount();
        BankAccount receiver = new BankAccount();

        sender.deposit(25);

        assertThrows(IllegalArgumentException.class,
                () -> sender.transfer(50, receiver));

        assertEquals(1, sender.getTransactionHistory().size());
        assertTrue(receiver.getTransactionHistory().isEmpty());
        assertEquals(25.0, sender.getBalance(), 0.01);
        assertEquals(0.0, receiver.getBalance(), 0.01);
    }

    @Test
    public void testClosedDestinationDoesNotReceiveTransfer() {
        BankAccount sender = new BankAccount();
        BankAccount receiver = new BankAccount();

        sender.deposit(100);
        receiver.close();

        assertThrows(IllegalArgumentException.class,
                () -> sender.transfer(25, receiver));

        assertEquals(100.0, sender.getBalance(), 0.01);
        assertEquals(0.0, receiver.getBalance(), 0.01);
        assertEquals(1, sender.getTransactionHistory().size());
        assertTrue(receiver.getTransactionHistory().isEmpty());
    }

    @Test
    public void testCannotTransferToSameAccount() {
        BankAccount account = new BankAccount();
        account.deposit(100);

        assertThrows(IllegalArgumentException.class,
                () -> account.transfer(25, account));

        assertEquals(100.0, account.getBalance(), 0.01);
        assertEquals(1, account.getTransactionHistory().size());
    }

    @Test
    public void testTransactionsWithinDateRange() {
        BankAccount account = new BankAccount();

        account.deposit(100);
        account.withdraw(25);

        LocalDate date = account.getTransactionHistory()
            .get(0).getTimestamp().toLocalDate();

        List<Transaction> filtered = account.getTransactionsByDate(
            date.minusDays(1), date.plusDays(1));

        assertEquals(2, filtered.size());
        assertEquals(100.0, filtered.get(0).getAmount(), 0.001);
        assertEquals(25.0, filtered.get(1).getAmount(), 0.001);
    }

    @Test
    public void testTransactionsOutsideDateRange() {
        BankAccount account = new BankAccount();

        account.deposit(100);

        LocalDate date = account.getTransactionHistory()
            .get(0).getTimestamp().toLocalDate();

        List<Transaction> filtered = account.getTransactionsByDate(
            date.minusDays(10), date.minusDays(1));

        assertTrue(filtered.isEmpty());
        assertEquals(1, account.getTransactionHistory().size());
    }

    @Test
    public void testTransactionsOnBoundaryDate() {
        BankAccount account = new BankAccount();

        account.deposit(50);

        LocalDate date = account.getTransactionHistory()
                .get(0).getTimestamp().toLocalDate();

        List<Transaction> filtered =
                account.getTransactionsByDate(date, date);

        assertEquals(1, filtered.size());
        assertEquals(50.0, filtered.get(0).getAmount(), 0.001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidTransactionDateRange() {
        BankAccount account = new BankAccount();

        LocalDate today = LocalDate.now();

        account.getTransactionsByDate(
                today.plusDays(1), today);
    }

    @Test
    public void testAccountStartsUnfrozen() {
        BankAccount account = new BankAccount();
        assertFalse(account.isFrozen());
    }

    @Test
    public void testFreezeAndUnfreezeAccount() {
        BankAccount account = new BankAccount();
        account.freeze();
        assertTrue(account.isFrozen());

        account.unfreeze();
        assertFalse(account.isFrozen());
    }

    @Test
    public void testFrozenAccountBlocksWithdrawal() {
        BankAccount account = new BankAccount();
        account.deposit(100);
        account.freeze();

        assertThrows(IllegalStateException.class, () -> account.withdraw(50));
        assertEquals(100.0, account.getBalance(), 0.01);
    }

    @Test
    public void testFrozenAccountBlocksTransfer() {
        BankAccount source = new BankAccount();
        BankAccount dest = new BankAccount();
        source.deposit(100);
        source.freeze();

        assertThrows(IllegalStateException.class, () -> source.transfer(50, dest));
        assertEquals(100.0, source.getBalance(), 0.01);
        assertEquals(0.0, dest.getBalance(), 0.01);
    }

    @Test
    public void testFrozenAccountStillAllowsDepositsAndBalanceCheck() {
        BankAccount account = new BankAccount();
        account.freeze();

        account.deposit(75);
        assertEquals(75.0, account.getBalance(), 0.01);
    }

    @Test
    public void testUnfrozenAccountAllowsWithdrawalAgain() {
        BankAccount account = new BankAccount();
        account.deposit(100);
        account.freeze();
        account.unfreeze();

        account.withdraw(40);
        assertEquals(60.0, account.getBalance(), 0.01);
    }

    @Test
    public void testRecentTransactionsFewerThanFive() {
        BankAccount account = new BankAccount();
        account.deposit(10);
        account.deposit(20);
        account.deposit(30);

        List<Transaction> recent = account.getRecentTransactions();

        assertEquals(3, recent.size());
        assertEquals(30.0, recent.get(0).getAmount(), 0.001);
        assertEquals(20.0, recent.get(1).getAmount(), 0.001);
        assertEquals(10.0, recent.get(2).getAmount(), 0.001);
    }

    @Test
    public void testRecentTransactionsMoreThanFive() {
        BankAccount account = new BankAccount();
        for (int i = 1; i <= 7; i++) {
            account.deposit(i * 10);
        }

        List<Transaction> recent = account.getRecentTransactions();

        assertEquals(5, recent.size());

        for (int i = 0; i < 5; i++) {
            assertEquals(70.0 - (i * 10), recent.get(i).getAmount(), 0.001);
        }
        assertEquals(7, account.getTransactionHistory().size());
        }

    @Test
    public void testSavingsGoalsAreSeparateForEachAccount() {
        BankAccount first = new BankAccount();
        BankAccount second = new BankAccount();

        first.getSettings().setSavingsGoal(500);
        second.getSettings().setSavingsGoal(1000);

        assertEquals(500.0, first.getSettings().getSavingsGoal(), 0.01);
        assertEquals(1000.0, second.getSettings().getSavingsGoal(), 0.01);
    }

    @Test
    public void testSavingsGoalProgressFollowsBalance() {
        BankAccount account = new BankAccount();
        account.deposit(125);
        account.getSettings().setSavingsGoal(500);

        assertEquals(25.0, account.getSettings().getSavingsGoalProgressPercent(account.getBalance()), 0.01);

        account.deposit(125);
        assertEquals(50.0, account.getSettings().getSavingsGoalProgressPercent(account.getBalance()), 0.01);

        account.withdraw(50);
        assertEquals(40.0, account.getSettings().getSavingsGoalProgressPercent(account.getBalance()), 0.01);
    }

        @Test
    public void testWithdrawalTriggersAlert() {
        BankAccount account = new BankAccount();
        account.deposit(100);
        account.getSettings().setLowBalanceThreshold(50);

        account.withdraw(60);

        assertTrue(account.getSettings().isLowBalance(account.getBalance()));
    }

    @Test
    public void testDepositClearsAlert() {
        BankAccount account = new BankAccount();
        account.getSettings().setLowBalanceThreshold(50);

        assertTrue(account.getSettings().isLowBalance(account.getBalance()));

        account.deposit(100);

        assertFalse(account.getSettings().isLowBalance(account.getBalance()));
    }

    @Test
    public void testTransferTriggersAlert() {
        BankAccount source = new BankAccount();
        BankAccount destination = new BankAccount();

        source.deposit(100);
        source.getSettings().setLowBalanceThreshold(50);

        source.transfer(75, destination);

        assertTrue(source.getSettings().isLowBalance(source.getBalance()));
        assertFalse(destination.getSettings().isLowBalance(destination.getBalance()));
    }

    @Test
    public void testAccountsHaveIndependentAlerts() {
        BankUser user = new BankUser();

        BankAccount first = user.getAccount(0);
        BankAccount second = user.createAccount();

        first.deposit(30);
        second.deposit(30);

        first.getSettings().setLowBalanceThreshold(50);
        second.getSettings().setLowBalanceThreshold(20);

        assertTrue(first.getSettings().isLowBalance(first.getBalance()));
        assertFalse(second.getSettings().isLowBalance(second.getBalance()));
    }
}
