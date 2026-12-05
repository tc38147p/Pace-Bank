public class User {
    private String accountNumber;
    private String name;
    private String password;
    private double balance;

    public User(String accountNumber, String name, String password) {
        this.accountNumber = accountNumber;
        this.name = name;
        this.password = password;
        this.balance = 0.0; // New accounts start at $0.00
    }

    // Encapsulated password verification
    public boolean checkPassword(String inputPassword) {
        return this.password.equals(inputPassword);
    }

    // Getters
    public String getAccountNumber() {
        return accountNumber;
    }

    public String getName() {
        return name;
    }

    public double getBalance() {
        return balance;
    }
}
//2