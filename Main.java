import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        BankSystem bank = new BankSystem();
        Scanner scanner = new Scanner(System.in);
        User currentUser = null;

        while (true) {
            if (currentUser == null) {
                // --- LOGGED OUT MENU ---
                System.out.println("\n=== WELCOME TO PACE BANK ===");
                pause(600);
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

                    pause(400);
                    bank.createAccount(name, password);
                    pause(1000);

                } else if (choice.equals("2")) {
                    System.out.print("Enter Account Number or Name: ");
                    String id = scanner.nextLine();
                    System.out.print("Enter Password: ");
                    String password = scanner.nextLine();

                    pause(400);
                    currentUser = bank.login(id, password);
                    if (currentUser != null) {
                        System.out.println("Welcome back, " + currentUser.getName() + "!");
                    } else {
                        System.out.println("Invalid login credentials. Please try again.");
                    }
                    pause(800);

                } else if (choice.equals("3")) {
                    bank.saveAllData();
                    System.out.println("Goodbye!");
                    pause(500);
                    break;
                } else {
                    System.out.println("Invalid option.");
                    pause(600);
                }

            } else {
                // --- LOGGED IN DASHBOARD ---
                System.out.println("\n=== ACCOUNT DASHBOARD (" + currentUser.getName() + " | #" + currentUser.getAccountNumber() + ") ===");
                pause(500);
                System.out.println("1. Check Balance");
                System.out.println("2. Deposit Money");
                System.out.println("3. Withdraw Money");
                System.out.println("4. View Recent Transactions");
                System.out.println("5. Send Money");
                System.out.println("6. Sort Transaction History");
                System.out.println("7. Log Out");
                System.out.print("Choose an option: ");

                String choice = scanner.nextLine();

                if (choice.equals("1")) {
                    pause(300);
                    System.out.printf("Current Balance: $%.2f%n", currentUser.getBalance());
                    pause(1000);

                } else if (choice.equals("2")) {
                    System.out.print("Enter amount to deposit: $");
                    try {
                        double amount = Double.parseDouble(scanner.nextLine());
                        pause(400);
                        currentUser.deposit(amount);
                        bank.saveAllData();
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid amount. Please enter a valid number.");
                    }
                    pause(1000);

                } else if (choice.equals("3")) {
                    System.out.print("Enter amount to withdraw: $");
                    try {
                        double amount = Double.parseDouble(scanner.nextLine());
                        pause(400);
                        currentUser.withdraw(amount);
                        bank.saveAllData();
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid amount. Please enter a valid number.");
                    }
                    pause(1000);

                } else if (choice.equals("4")) {
                    pause(400);
                    currentUser.printRecentTransactions();
                    pause(1500);

                } else if (choice.equals("5")) {
                    System.out.print("Enter Recipient Account Number or Name: ");
                    String recipientId = scanner.nextLine();
                    System.out.print("Enter amount to send: $");
                    try {
                        double amount = Double.parseDouble(scanner.nextLine());
                        pause(400);
                        bank.queueTransfer(currentUser.getAccountNumber(), recipientId, amount);
                        bank.processTransfers();
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid amount. Please enter a valid number.");
                    }
                    pause(1200);

                } else if (choice.equals("6")) {
                    System.out.println("Sort by: 1. Amount (Price) | 2. Date");
                    System.out.print("Choose an option: ");
                    String sortChoice = scanner.nextLine();
                    pause(400);
                    if (sortChoice.equals("1")) {
                        currentUser.printSortedTransactions(true);
                    } else if (sortChoice.equals("2")) {
                        currentUser.printSortedTransactions(false);
                    } else {
                        System.out.println("Invalid sort option.");
                    }
                    pause(1500);

                } else if (choice.equals("7")) {
                    bank.saveAllData();
                    currentUser = null;
                    System.out.println("You have been logged out.");
                    pause(800);

                } else {
                    System.out.println("Invalid option.");
                    pause(600);
                }
            }
        }
        scanner.close();
    }

    public static void pause(int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
