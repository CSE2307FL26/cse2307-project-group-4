package test;

import main.LoginService;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class AdministratorLoginTest {

    @Test
    public void testAdministratorCanLogIn() {
        LoginService service = new LoginService();
        service.registerAdministrator("admin", "adminPassword");

        assertTrue(service.login("admin", "adminPassword"));
        assertTrue(service.isAdministrator());
        assertDoesNotThrow(() -> service.requireAdministrator());
    }

    @Test
    public void testCustomerIsNotAdministrator() {
        LoginService service = new LoginService();
        service.registerUser("alice", "alicePassword");

        assertTrue(service.login("alice", "alicePassword"));
        assertFalse(service.isAdministrator());
        assertThrows(SecurityException.class,
                () -> service.requireAdministrator());
    }

    @Test
    public void testLoggedOutUserCannotAccessAdministratorFeatures() {
        LoginService service = new LoginService();

        assertFalse(service.isAdministrator());
        assertThrows(SecurityException.class,
                () -> service.requireAdministrator());
    }

    @Test
    public void testWrongAdministratorPasswordIsRejected() {
        LoginService service = new LoginService();
        service.registerAdministrator("admin", "adminPassword");

        assertFalse(service.login("admin", "wrongPassword"));
        assertFalse(service.isAdministrator());
        assertThrows(SecurityException.class,
                () -> service.requireAdministrator());
    }

    @Test
    public void testLogoutClearsAdministratorAccess() {
        LoginService service = new LoginService();
        service.registerAdministrator("admin", "adminPassword");
        service.login("admin", "adminPassword");

        service.logout();

        assertFalse(service.isAdministrator());
        assertThrows(SecurityException.class,
                () -> service.requireAdministrator());
    }

    @Test
    public void testCustomerLoginDoesNotKeepAdministratorAccess() {
        LoginService service = new LoginService();
        service.registerAdministrator("admin", "adminPassword");
        service.registerUser("alice", "alicePassword");

        assertTrue(service.login("admin", "adminPassword"));
        assertTrue(service.isAdministrator());

        assertTrue(service.login("alice", "alicePassword"));

        assertFalse(service.isAdministrator());
        assertThrows(SecurityException.class,
                () -> service.requireAdministrator());
    }

    @Test
    public void testFailedLoginClearsAdministratorAccess() {
        LoginService service = new LoginService();
        service.registerAdministrator("admin", "adminPassword");
        service.login("admin", "adminPassword");

        assertFalse(service.login("admin", "wrongPassword"));

        assertFalse(service.isAdministrator());
        assertThrows(SecurityException.class,
                () -> service.requireAdministrator());
    }

    @Test
    public void testAdministratorRegistrationCannotOverwriteCustomer() {
        LoginService service = new LoginService();
        service.registerUser("alice", "alicePassword");

        assertThrows(IllegalArgumentException.class,
                () -> service.registerAdministrator("alice", "newPassword"));

        assertTrue(service.login("alice", "alicePassword"));
        assertFalse(service.isAdministrator());
    }
}