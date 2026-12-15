
package main;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class Customer {

    private final String username;
    private final List<String> accountIds = new ArrayList<>();
    private final Map<String, String> accountNicknames = new LinkedHashMap<>();
    private byte[] passwordHash;
    private byte[] salt;

    public Customer(String username, String password) {
        if (username == null || username.trim().isEmpty() || username.contains(" ")) {
            throw new IllegalArgumentException("Username cannot be empty or contain spaces.");
        }

        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }

        this.username = username;
        this.salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        this.passwordHash = hashPassword(password);
    }

    public String getUsername() {
        return username;
    }

    public boolean checkPassword(String password) {
        if (password == null) {
            return false;
        }

        byte[] enteredHash = hashPassword(password);
        return MessageDigest.isEqual(passwordHash, enteredHash);
    }

    public void changePassword(String currentPassword, String newPassword) {
        if (!checkPassword(currentPassword)) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }

        if (newPassword == null || newPassword.isEmpty()) {
            throw new IllegalArgumentException("New password cannot be empty.");
        }

        if (checkPassword(newPassword)) {
            throw new IllegalArgumentException("New password must be different.");
        }

        this.passwordHash = hashPassword(newPassword);
    }

    private byte[] hashPassword(String password) {
        char[] characters = password.toCharArray();

        PBEKeySpec spec = new PBEKeySpec(characters, salt, 120000, 256);

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            return factory.generateSecret(spec).getEncoded();

        } catch (Exception e) {
            throw new IllegalStateException("Could not hash password.", e);

        } finally {
            spec.clearPassword();
            Arrays.fill(characters, '\0');
        }
    }

    public void addAccount(String accountId) {
        if (accountId == null || accountId.isEmpty()) {
            throw new IllegalArgumentException("Account ID cannot be empty.");
        }

        if (ownsAccount(accountId)) {
            throw new IllegalArgumentException("Customer already owns this account.");
        }

        accountIds.add(accountId);
    }

    boolean ownsAccount(String accountId) {
        return accountIds.contains(accountId);
    }

    public void setAccountNickname(String accountId, String nickname) {
        if (!ownsAccount(accountId)) {
            throw new IllegalArgumentException("This account does not belong to the customer.");
        }
        if (nickname == null || nickname.trim().isEmpty()) {
            throw new IllegalArgumentException("Nickname cannot be empty.");
        }

        accountNicknames.put(accountId, nickname.trim());
    }

    public String getAccountLabel(String accountId) {
        String nickname = accountNicknames.get(accountId);
        if (nickname == null) {
            return accountId;
        }
        return accountId + " (" + nickname + ")";
    }

    public void removeAccount(String accountId) {
        accountIds.remove(accountId);
        accountNicknames.remove(accountId);
    }

    public List<String> getAccountIds() {
        return new ArrayList<>(accountIds);
    }
}
