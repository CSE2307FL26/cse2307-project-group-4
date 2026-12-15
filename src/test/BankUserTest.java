package test;

import main.BankAccount;
import main.BankUser;
import static org.junit.Assert.*;
import org.junit.Test;

public class BankUserTest {
    @Test
    public void testCustomerStartsWithOneAccount() {
        BankUser user = new BankUser();
        assertEquals(1, user.getAccountNumber());
    }

    @Test
    public void testCreateNewAccounts() {
        BankUser user = new BankUser();
        user.createAccount();
        user.createAccount();
        assertEquals(3, user.getAccountNumber());
    }

    @Test
    public void testAccountsAreSeperate() {
        BankUser user = new BankUser();

        BankAccount firstAccount = user.getAccount(0);
        BankAccount secondAccount = user.createAccount();

        firstAccount.deposit(100);

        assertEquals(100.0, firstAccount.getBalance(), 0.01);
        assertEquals(0.0, secondAccount.getBalance(), 0.01);
    }

    @Test
    public void testFirstAccountIsActive() {
        BankUser user = new BankUser();

        assertSame(user.getAccount(0), user.getActiveAccount());
    }

    @Test
    public void testCustomerCanSwitchActiveAccount() {
        BankUser user = new BankUser();
        BankAccount secondAccount = user.createAccount();

        user.setActiveAccount(secondAccount);
        assertSame(secondAccount, user.getActiveAccount());

        user.setActiveAccount(user.getAccount(0));
        assertSame(user.getAccount(0), user.getActiveAccount());
    }

    @Test
    public void testCannotSelectAnotherCustomersAccount() {
        BankUser user = new BankUser();
        BankUser otherUser = new BankUser();

        assertThrows(IllegalArgumentException.class,
                () -> user.setActiveAccount(otherUser.getAccount(0)));

        assertSame(user.getAccount(0), user.getActiveAccount());
    }

    @Test
    public void testCannotSelectClosedAccount() {
        BankUser user = new BankUser();
        BankAccount secondAccount = user.createAccount();
        secondAccount.close();

        assertThrows(IllegalArgumentException.class,
                () -> user.setActiveAccount(secondAccount));

        assertSame(user.getAccount(0), user.getActiveAccount());
    }

    @Test
    public void testClosingActiveAccountSelectsAnotherOpenAccount() {
        BankUser user = new BankUser();
        BankAccount secondAccount = user.createAccount();

        user.getActiveAccount().close();

        assertSame(secondAccount, user.getActiveAccount());
    }

    @Test
    public void testAllAccountsClosedLeavesNoActiveAccount() {
        BankUser user = new BankUser();

        user.getAccount(0).close();

        assertNull(user.getActiveAccount());
    }

    @Test
    public void testNewAccountBecomesActiveWhenOthersAreClosed() {
        BankUser user = new BankUser();
        user.getAccount(0).close();

        BankAccount newAccount = user.createAccount();

        assertSame(newAccount, user.getActiveAccount());
    }

    @Test
    public void testTransactionsUseActiveAccount() {
        BankUser user = new BankUser();
        BankAccount secondAccount = user.createAccount();
        user.setActiveAccount(secondAccount);

        user.getActiveAccount().deposit(100);
        user.getActiveAccount().withdraw(25);

        assertEquals(75, secondAccount.getBalance(), 0.01);
        assertEquals(0, user.getAccount(0).getBalance(), 0.01);
    }

    @Test
    public void testCustomerCanChangePassword() {
        BankUser user = new BankUser("alex", "oldPassword");

        user.changePassword("oldPassword", "newPassword");

        assertTrue(user.checkPassword("newPassword"));
        assertFalse(user.checkPassword("oldPassword"));
    }

    @Test
    public void testWrongCurrentPasswordIsRejected() {
        BankUser user = new BankUser("alex", "oldPassword");

        assertThrows(IllegalArgumentException.class,
                () -> user.changePassword("wrongPassword", "newPassword"));

        assertTrue(user.checkPassword("oldPassword"));
    }

    @Test
    public void testNullCurrentPasswordIsRejected() {
        BankUser user = new BankUser("alex", "oldPassword");

        assertThrows(IllegalArgumentException.class,
                () -> user.changePassword(null, "newPassword"));

        assertTrue(user.checkPassword("oldPassword"));
    }

    @Test
    public void testBlankOrNullNewPasswordIsRejected() {
        BankUser user = new BankUser("alex", "oldPassword");
        String[] invalidPasswords = { "", "   ", "\t", null };

        for (String password : invalidPasswords) {
            assertThrows(IllegalArgumentException.class,
                    () -> user.changePassword("oldPassword", password));
            assertTrue(user.checkPassword("oldPassword"));
        }
    }

    @Test
    public void testChangingPasswordOnlyAffectsThatCustomer() {
        BankUser alex = new BankUser("alex", "oldPassword");
        BankUser sam = new BankUser("sam", "oldPassword");

        alex.changePassword("oldPassword", "newPassword");

        assertTrue(alex.checkPassword("newPassword"));
        assertTrue(sam.checkPassword("oldPassword"));
        assertFalse(sam.checkPassword("newPassword"));
    }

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
