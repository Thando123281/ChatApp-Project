import chatapp.Login;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        // Registration
        System.out.println("=== REGISTER ===");

        System.out.print("Enter username: ");
        String username = input.nextLine();

        System.out.print("Enter password: ");
        String password = input.nextLine();

        System.out.print("Enter SA cell number (+27...): ");
        String cell = input.nextLine();

        Login user = new Login(username, password, cell);

        String registrationMessage = user.registerUser();
        System.out.println(registrationMessage);

        // Only allow login if registration passed
        if (registrationMessage.equals("User registered successfully.")) {

            System.out.println("\n=== LOGIN ===");

            System.out.print("Enter username: ");
            String loginUser = input.nextLine();

            System.out.print("Enter password: ");
            String loginPass = input.nextLine();

            boolean success = user.loginUser(loginUser, loginPass);
            System.out.println(user.returnLoginStatus(success));
        }
    }
}
