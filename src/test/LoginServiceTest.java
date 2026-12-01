package test;

import main.BankUser;
import main.LoginService;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class LoginServiceTest {

    @Test
    public void testCorrectCredentialsLogIn() {
        LoginService service = new LoginService();
        BankUser alice = service.registerUser("alice", "alicePassword");

        assertTrue(service.login("alice", "alicePassword"));
        assertSame(alice, service.getCurrentUser());
    }

    @Test
    public void testWrongPasswordIsRejected() {
        LoginService service = new LoginService();
        service.registerUser("alice", "alicePassword");

        assertFalse(service.login("alice", "wrongPassword"));
        assertThrows(IllegalStateException.class,
                () -> service.getCurrentUser());
    }

    @Test
    public void testUnknownUsernameIsRejected() {
        LoginService service = new LoginService();

        assertFalse(service.login("unknown", "somePassword"));
        assertThrows(IllegalStateException.class,
                () -> service.getCurrentUser());
    }

    @Test
    public void testMustLogInBeforeAccessingUser() {
        LoginService service = new LoginService();

        assertThrows(IllegalStateException.class,
                () -> service.getCurrentUser());
    }

    @Test
    public void testCustomersAccessTheirOwnAccounts() {
        LoginService service = new LoginService();
        BankUser alice = service.registerUser("alice", "alicePassword");
        BankUser bob = service.registerUser("bob", "bobPassword");

        alice.getAccount(0).deposit(100);
        alice.createAccount().deposit(200);
        bob.getAccount(0).deposit(50);

        assertTrue(service.login("alice", "alicePassword"));
        assertSame(alice, service.getCurrentUser());
        assertEquals(2, service.getCurrentUser().getAccountNumber());

        service.logout();

        assertTrue(service.login("bob", "bobPassword"));
        assertSame(bob, service.getCurrentUser());
        assertEquals(1, service.getCurrentUser().getAccountNumber());
        assertEquals(50,
                service.getCurrentUser().getAccount(0).getBalance(), 0.001);

        // Bob cannot select Alice's second account using its index.
        assertThrows(IndexOutOfBoundsException.class,
                () -> service.getCurrentUser().getAccount(1));

        // Updating Bob's account does not change Alice's.
        service.getCurrentUser().getAccount(0).deposit(10);
        assertEquals(60, bob.getAccount(0).getBalance(), 0.001);
        assertEquals(100, alice.getAccount(0).getBalance(), 0.001);
    }

    @Test
    public void testLogoutRemovesAccess() {
        LoginService service = new LoginService();
        service.registerUser("alice", "alicePassword");
        service.login("alice", "alicePassword");

        service.logout();

        assertThrows(IllegalStateException.class,
                () -> service.getCurrentUser());
    }

    @Test
    public void testFailedLoginClearsPreviousSession() {
        LoginService service = new LoginService();
        service.registerUser("alice", "alicePassword");
        service.registerUser("bob", "bobPassword");
        service.login("alice", "alicePassword");

        assertFalse(service.login("bob", "wrongPassword"));

        // A failed login must not leave Alice's accounts accessible.
        assertThrows(IllegalStateException.class,
                () -> service.getCurrentUser());
    }
}