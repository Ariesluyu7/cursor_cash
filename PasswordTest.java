import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordTest {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        // Test password encryption
        String rawPassword = "password123";
        String encodedPassword = encoder.encode(rawPassword);
        System.out.println("Raw password: " + rawPassword);
        System.out.println("Encoded password: " + encodedPassword);
        
        // Test password verification
        boolean matches = encoder.matches(rawPassword, encodedPassword);
        System.out.println("Password verification result: " + matches);
        
        // Test database password
        String dbPassword = "$2a$10$tkXxrXph1zAmSzoRr3ZpUeFQmoNjmsF5ltyVaxLRYJKZsBeGC9dQ.";
        boolean dbMatches = encoder.matches(rawPassword, dbPassword);
        System.out.println("Database password verification: " + dbMatches);
    }
}
