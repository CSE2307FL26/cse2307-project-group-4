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
    private BankUser currentUser;

    public BankUser registerUser(String username, String password) {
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
                new CustomerLogin(user, salt, passwordHash));

        return user;
    }

    public boolean login(String username, String password) {
        // Never retain a previous customer's session after a login attempt.
        currentUser = null;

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

        currentUser = customer.user;
        return true;
    }

    public BankUser getCurrentUser() {
        if (currentUser == null) {
            throw new IllegalStateException(
                    "You must log in before accessing accounts.");
        }

        return currentUser;
    }

    public void logout() {
        currentUser = null;
    }

    private static byte[] hashPassword(String password, byte[] salt) {
        PBEKeySpec specification = new PBEKeySpec(
                password.toCharArray(), salt, 600_000, 256);

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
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

        private CustomerLogin(
                BankUser user, byte[] salt, byte[] passwordHash) {
            this.user = user;
            this.salt = salt;
            this.passwordHash = passwordHash;
        }
    }
}