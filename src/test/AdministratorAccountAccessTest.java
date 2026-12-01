package test;

import main.BankUser;
import main.LoginService;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class AdministratorAccountAccessTest {

    @Test
    public void testAdministratorCanAccessCustomerAccounts() {
        LoginService service = new LoginService();
        BankUser alice = service.registerUser("alice", "alicePassword");
        service.registerAdministrator("admin", "adminPassword");
        alice.getAccount(0).deposit(100);

        service.login("admin", "adminPassword");

        BankUser selectedCustomer =
                service.getCustomerForAdministration("alice");

        assertSame(alice, selectedCustomer);
        assertEquals(100,
                selectedCustomer.getAccount(0).getBalance(), 0.001);
    }

    @Test
    public void testCustomerCannotUseAdministratorLookup() {
        LoginService service = new LoginService();
        service.registerUser("alice", "alicePassword");
        service.registerUser("bob", "bobPassword");
        service.login("bob", "bobPassword");

        assertThrows(SecurityException.class,
                () -> service.getCustomerForAdministration("alice"));
    }

    @Test
    public void testLoggedOutUserCannotUseAdministratorLookup() {
        LoginService service = new LoginService();
        service.registerUser("alice", "alicePassword");

        assertThrows(SecurityException.class,
                () -> service.getCustomerForAdministration("alice"));
    }

    @Test
    public void testUnknownCustomerIsRejected() {
        LoginService service = new LoginService();
        service.registerAdministrator("admin", "adminPassword");
        service.login("admin", "adminPassword");

        assertThrows(IllegalArgumentException.class,
                () -> service.getCustomerForAdministration("unknown"));
    }

    @Test
    public void testAdministratorIsNotListedAsCustomer() {
        LoginService service = new LoginService();
        service.registerAdministrator("admin", "adminPassword");
        service.login("admin", "adminPassword");

        assertThrows(IllegalArgumentException.class,
                () -> service.getCustomerForAdministration("admin"));
    }
}