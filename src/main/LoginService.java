package main;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class LoginService {

    private final Map<String, CustomerLogin> customers = new HashMap<>();
    private CustomerLogin currentLogin;

    public BankUser registerUser(String username, String password) {
        return register(username, password, false);
    }

    // Called by trusted application setup, not public registration.
    public BankUser registerAdministrator(String username, String password) {
        return register(username, password, true);
    }

    private BankUser register(
            String username, String password, boolean administrator) {

        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {
            throw new IllegalArgumentException(
                    "Username and password are required.");
        }

        if (customers.containsKey(username)) {
            throw new IllegalArgumentException(
                    "That username is already registered.");
        }

        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        byte[] passwordHash = hashPassword(password, salt);
        BankUser user = new BankUser();

        customers.put(username,
                new CustomerLogin(user, salt, passwordHash, administrator));

        return user;
    }

    public boolean login(String username, String password) {
        // Clear the previous user and permissions before every attempt.
        currentLogin = null;

        if (username == null || password == null) {
            return false;
        }

        CustomerLogin customer = customers.get(username);

        if (customer == null) {
            return false;
        }

        byte[] suppliedHash = hashPassword(password, customer.salt);

        if (!MessageDigest.isEqual(customer.passwordHash, suppliedHash)) {
            return false;
        }

        currentLogin = customer;
        return true;
    }

    public BankUser getCurrentUser() {
        if (currentLogin == null) {
            throw new IllegalStateException(
                    "You must log in before accessing accounts.");
        }

        return currentLogin.user;
    }

    public boolean isAdministrator() {
        return currentLogin != null && currentLogin.administrator;
    }

    public void requireAdministrator() {
        if (!isAdministrator()) {
            throw new SecurityException(
                    "Administrator access is required.");
        }
    }

    public BankUser getCustomerForAdministration(String username) {
        requireAdministrator();

        CustomerLogin customer = customers.get(username);

        if (customer == null || customer.administrator) {
            throw new IllegalArgumentException("Customer not found.");
        }

        return customer.user;
    }

    public void logout() {
        currentLogin = null;
    }

    private static byte[] hashPassword(String password, byte[] salt) {
        PBEKeySpec specification = new PBEKeySpec(
                password.toCharArray(), salt, 600_000, 256);

        try {
            SecretKeyFactory factory
                    = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return factory.generateSecret(specification).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(
                    "Password hashing is unavailable.", e);
        } finally {
            specification.clearPassword();
        }
    }

    private static class CustomerLogin {

        private final BankUser user;
        private final byte[] salt;
        private final byte[] passwordHash;
        private final boolean administrator;

        private CustomerLogin(
                BankUser user,
                byte[] salt,
                byte[] passwordHash,
                boolean administrator) {
            this.user = user;
            this.salt = salt;
            this.passwordHash = passwordHash;
            this.administrator = administrator;
        }
    }
}
