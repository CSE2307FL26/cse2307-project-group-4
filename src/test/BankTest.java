package test;

import main.Bank;
import main.BankUser;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.fail;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.Test;

public class BankTest {

    @Test
    public void testRegisterAndLoginSuccess() {
        Bank bank = new Bank();
        bank.register("alice", "pass123");

        BankUser loggedIn = bank.login("alice", "pass123");
        assertNotNull(loggedIn);
        assertEquals("alice", loggedIn.getUsername());
    }

    @Test
    public void testRegisterDuplicateUsernameThrowsException() {
        Bank bank = new Bank();
        bank.register("alice", "pass123");

        try {
            bank.register("alice", "differentPass");
            fail("Should throw an exception for duplicate username");
        } catch (IllegalArgumentException e) {
            // test passes
        }
    }

    @Test
    public void testLoginWrongPasswordThrowsException() {
        Bank bank = new Bank();
        bank.register("alice", "pass123");

        try {
            bank.login("alice", "wrongPass");
            fail("Should throw an exception for wrong password");
        } catch (IllegalArgumentException e) {
            // test passes
        }
    }

    @Test
    public void testLoginNonExistentUserThrowsException() {
        Bank bank = new Bank();

        try {
            bank.login("ghost", "pass123");
            fail("Should throw an exception for non-existent user");
        } catch (IllegalArgumentException e) {
            // test passes
        }
    }

    @Test
    public void testAccountIsolationBetweenUsers() {
        Bank bank = new Bank();
        bank.register("alice", "pass123");
        bank.register("bob", "secret");

        BankUser alice = bank.login("alice", "pass123");
        BankUser bob = bank.login("bob", "secret");

        alice.getAccount(0).deposit(200);

        assertNotSame(alice.getAccount(0), bob.getAccount(0));
        assertEquals(200, alice.getAccount(0).getBalance(), 0.01);
        assertEquals(0, bob.getAccount(0).getBalance(), 0.01);
    }

    @Test
    public void testRegularUserIsNotAdmin() {
        Bank bank = new Bank();
        BankUser alice = bank.register("alice", "pass123");
        assertFalse(alice.isAdmin());
    }

    @Test
    public void testDefaultAdminLogin() {
        Bank bank = new Bank();
        BankUser admin = bank.login("admin", "admin123");
        assertTrue(admin.isAdmin());
    }

    @Test
    public void testGetUserByUsername() {
        Bank bank = new Bank();
        bank.register("alice", "pass123");

        BankUser found = bank.getUser("alice");
        assertNotNull(found);
        assertEquals("alice", found.getUsername());
    }

    @Test
    public void testTransferToAnotherUserSuccess() {
        Bank bank = new Bank();
        BankUser alice = bank.register("alice", "pass123");
        BankUser bob = bank.register("bob", "secret");

        alice.getActiveAccount().deposit(200);
        bank.transferToUser(alice, "bob", 75);

        assertEquals(125.0, alice.getActiveAccount().getBalance(), 0.01);
        assertEquals(75.0, bob.getActiveAccount().getBalance(), 0.01);
    }

    @Test
    public void testTransferToNonExistentUser() {
        Bank bank = new Bank();
        BankUser alice = bank.register("alice", "pass123");
        alice.getActiveAccount().deposit(100);

        try {
            bank.transferToUser(alice, "ghost", 50);
            fail("Should throw an exception for non-existent recipient");
        } catch (IllegalArgumentException e) {
            assertEquals(100.0, alice.getActiveAccount().getBalance(), 0.01);
        }
    }

    @Test
    public void testTransferToSelf() {
        Bank bank = new Bank();
        BankUser alice = bank.register("alice", "pass123");
        alice.getActiveAccount().deposit(100);

        try {
            bank.transferToUser(alice, "alice", 50);
            fail("Should throw an exception when transferring to self via username");
        } catch (IllegalArgumentException e) {
            assertEquals(100.0, alice.getActiveAccount().getBalance(), 0.01);
        }
    }

    @Test
    public void testTransferToUserWithNoOpenAccounts() {
        Bank bank = new Bank();
        BankUser alice = bank.register("alice", "pass123");
        BankUser bob = bank.register("bob", "secret");

        alice.getActiveAccount().deposit(100);
        bob.getActiveAccount().close();

        try {
            bank.transferToUser(alice, "bob", 50);
            fail("Should throw an exception when recipient has no open accounts");
        } catch (IllegalStateException e) {
            assertEquals(100.0, alice.getActiveAccount().getBalance(), 0.01);
        }
    }
}