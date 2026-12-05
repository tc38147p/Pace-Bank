import java.util.HashMap;

public class BankSystem {
    private HashMap<String, User> usersByAccountNum;
    private HashMap<String, User> usersByName;
    private int nextAccountNumber = 1001; // Auto-generates unique IDs

    public BankSystem() {
        usersByAccountNum = new HashMap<>();
        usersByName = new HashMap<>();
    }

    // 1. Create an Account
    public User createAccount(String name, String password) {
        String lowerName = name.toLowerCase();

        // Prevent duplicate usernames
        if (usersByName.containsKey(lowerName)) {
            System.out.println("Error: An account with that name already exists.");
            return null;
        }

        // Generate a unique account number (e.g., "1001")
        String accNum = String.valueOf(nextAccountNumber++);
        User newUser = new User(accNum, name, password);

        // Add the exact same User object to both Hash Maps
        usersByAccountNum.put(accNum, newUser);
        usersByName.put(lowerName, newUser);

        System.out.println("Account created! Your Account Number is: " + accNum);
        return newUser;
    }

    // 2. Log In (Accepts either Account Number OR Name)
    public User login(String identifier, String password) {
        // Check account number map first
        User foundUser = usersByAccountNum.get(identifier);

        // If not found, check the name map
        if (foundUser == null) {
            foundUser = usersByName.get(identifier.toLowerCase());
        }

        // Verify user exists and password matches
        if (foundUser != null && foundUser.checkPassword(password)) {
            return foundUser; // Login successful
        }

        return null; // Invalid credentials
    }
}
//2