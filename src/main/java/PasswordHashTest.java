
import com.digitalverification.service.PasswordService;

public class PasswordHashTest {
    public static void main(String[] args) {

        PasswordService passwordService = new PasswordService();

        String password = "Password@123";

        String newHash = passwordService.hashPassword(password);

        System.out.println("New BCrypt Hash: " + newHash);
        System.out.println("Hash Length: " + newHash.length());
        System.out.println("Verification: "
                + passwordService.checkPassword(password, newHash));
    }
}
