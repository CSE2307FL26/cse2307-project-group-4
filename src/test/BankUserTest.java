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
}
