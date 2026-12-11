package Business.UserAccount;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

/**
 * Utility class for SHA-512 password hashing and verification.
 *
 * @author Chinh Nguyen
 */
public class PasswordUtil {

    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * Generates a salted SHA-512 hash for a plaintext password formatted as
     * <32-char-hex-salt>:<128-char-hex-hash>.
     */
    public static String hashPassword(String plainPassword) {
        if (plainPassword == null) {
            return null;
        }
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        String saltHex = HexFormat.of().formatHex(salt);
        String hashHex = sha512Hex(saltHex + plainPassword);
        return saltHex + ":" + hashHex;
    }
    
    /**
     * Verifies a candidate plaintext password against a stored salt:hash value.
     */
    public static boolean verifyPassword(String plainPassword, String storedValue) {
        if (plainPassword == null || storedValue == null) {
            return false;
        }
        String[] parts = storedValue.split(":");
        if (parts.length != 2) {
            return false;
        }
        String expectedHash = sha512Hex(parts[0] + plainPassword);
        return MessageDigest.isEqual(
                expectedHash.getBytes(StandardCharsets.UTF_8),
                parts[1].getBytes(StandardCharsets.UTF_8)
        );
    }

    /**
     * Computes a lowercase hexadecimal SHA-512 digest for the given UTF-8 string.
     */
    private static String sha512Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-512");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-512 algorithm unavailable", e);
        }
    }
    
}
