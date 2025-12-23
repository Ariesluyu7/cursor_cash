import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class TestPassword {
    public static void main(String[] args) {
        // Test BCrypt password verification
        String rawPassword = "123456";
        String encodedPassword = "$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi";
        
        System.out.println("Raw password: " + rawPassword);
        System.out.println("Encoded password: " + encodedPassword);
        
        // Simple test - check if the encoded password starts with $2a$
        if (encodedPassword.startsWith("$2a$")) {
            System.out.println("Password format looks correct (BCrypt)");
        } else {
            System.out.println("Password format is incorrect");
        }
        
        // Check password length
        System.out.println("Encoded password length: " + encodedPassword.length());
        
        // Check if it contains the expected BCrypt structure
        String[] parts = encodedPassword.split("\\$");
        System.out.println("BCrypt parts: " + parts.length);
        for (int i = 0; i < parts.length; i++) {
            System.out.println("Part " + i + ": " + parts[i]);
        }
    }
}

