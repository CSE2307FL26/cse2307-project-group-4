package test;

import main.Bank;
import main.BankUser;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.fail;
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
}