import java.util.Scanner;


public class Main {
    public static void main(String[] args) {
        BankSystem bank = new BankSystem();
        Scanner scanner = new Scanner(System.in);
        User currentUser = null; // Tracks who is currently logged in

        while (true) {
            if (currentUser == null) {
                // --- LOGGED OUT MENU ---
                System.out.println("\n=== WELCOME TO PACE BANK ===");
                
                pause(1000);
                
                System.out.println("1. Create an Account");
                System.out.println("2. Log In");
                System.out.println("3. Exit");
                System.out.print("Choose an option: ");
                
                String choice = scanner.nextLine();

                if (choice.equals("1")) {
                    System.out.print("Enter your name: ");
                    String name = scanner.nextLine();
                    System.out.print("Create a password: ");
                    String password = scanner.nextLine();

                    bank.createAccount(name, password);

                } else if (choice.equals("2")) {
                    System.out.print("Enter Account Number or Name: ");
                    String id = scanner.nextLine();
                    System.out.print("Enter Password: ");
                    String password = scanner.nextLine();

                    currentUser = bank.login(id, password);
                    if (currentUser != null) {
                        System.out.println("Welcome back, " + currentUser.getName() + "!");
                    } else {
                        System.out.println("Invalid login credentials. Please try again.");
                    }

                } else if (choice.equals("3")) {
                    System.out.println("Goodbye!");
                    break;
                } else {
                    System.out.println("Invalid option.");
                }

            } else {
                // --- LOGGED IN DASHBOARD ---
                pause(1000);
                System.out.println("\n=== ACCOUNT DASHBOARD (" + currentUser.getName() + " | #" + currentUser.getAccountNumber() + ") ===");
                System.out.println("1. Check Balance");
                System.out.println("2. Log Out");
                System.out.print("Choose an option: ");
                String choice = scanner.nextLine();

                if (choice.equals("1")) {
                    System.out.printf("Current Balance: $%.2f%n", currentUser.getBalance());
                } else if (choice.equals("2")) {
                    currentUser = null; // Logs the user out
                    System.out.println("You have been logged out.");
                } else {
                    System.out.println("Invalid option.");
                }
            }
        }
        scanner.close();
    }

    private static void pause(int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

//2