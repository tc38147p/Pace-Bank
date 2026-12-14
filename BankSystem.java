import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Queue;
import java.nio.file.Path; // JUnit tests
import java.nio.file.Paths;

public class BankSystem {
    private final File usersFile;
    private final File transactionsFile;
    private HashMap<String, User> usersByAccountNum;
    private HashMap<String, User> usersByName;
    private Queue<TransferRequest> transferQueue;
    private int nextAccountNumber = 1001;

    public BankSystem() { // Updated version of JUnit testing
        this(Paths.get("."));
    }

    public BankSystem(Path dataDirectory) { // Updated version for JUnit testing - dan

        usersFile = dataDirectory.resolve("transactions.txt").toFile();

        transactionsFile = dataDirectory.resolve("transaction.txt").toFile();

        usersByAccountNum = new HashMap<>();
        usersByName = new HashMap<>();
        transferQueue = new LinkedList<>();

        loadUsersFromFile();
        loadTransactionsFromFile();

    }

    // 1. Create an Account
    public User createAccount(String name, String password) {
        String lowerName = name.toLowerCase();

        if (usersByName.containsKey(lowerName)) {
            System.out.println("Error: An account with that name already exists.");
            return null;
        }

        String accNum = String.valueOf(nextAccountNumber++);
        User newUser = new User(accNum, name, password);

        usersByAccountNum.put(accNum, newUser);
        usersByName.put(lowerName, newUser);
        saveAllData();

        System.out.println("Account created! Your Account Number is: " + accNum);
        return newUser;
    }

    // 2. Log In
    public User login(String identifier, String password) {
        User foundUser = findUser(identifier);
        if (foundUser != null && foundUser.checkPassword(password)) {
            return foundUser;
        }
        return null;
    }

    public User findUser(String identifier) {
        User foundUser = usersByAccountNum.get(identifier);
        if (foundUser == null) {
            foundUser = usersByName.get(identifier.toLowerCase());
        }
        return foundUser;
    }

    // 3. Queue Transfer
    public void queueTransfer(String senderAccountNumber, String recipientIdentifier, double amount) {
        if (amount <= 0) {
            System.out.println("Transfer amount must be positive.");
            return;
        }

        TransferRequest request = new TransferRequest(senderAccountNumber, recipientIdentifier, amount);
        transferQueue.offer(request);
        System.out.println("Transfer queued: " + request);
        pause(600);
    }

    // 4. Process Transfers
    public void processTransfers() {
        if (transferQueue.isEmpty()) {
            System.out.println("No pending transfers in the queue.");
            return;
        }

        System.out.println("\n--- Processing Transfer Queue ---");
        pause(600);

        while (!transferQueue.isEmpty()) {
            TransferRequest req = transferQueue.poll();

            User sender = findUser(req.getSenderAccountNumber());
            User recipient = findUser(req.getRecipientIdentifier());

            if (sender == null || recipient == null) {
                System.out.println("Transfer failed: Recipient '" + req.getRecipientIdentifier() + "' not found.");
                pause(600);
                continue;
            }

            if (sender.getAccountNumber().equals(recipient.getAccountNumber())) {
                System.out.println("Transfer failed: Cannot transfer money to yourself.");
                pause(600);
                continue;
            }

            if (sender.getBalance() < req.getAmount()) {
                System.out.println("Transfer failed: Insufficient funds for " + sender.getName() + ".");
                pause(600);
                continue;
            }

            sender.withdraw(req.getAmount());
            pause(400);
            recipient.deposit(req.getAmount());
            pause(400);
            saveAllData();
            System.out.printf("Success! Transferred $%.2f from %s to %s.%n",
                    req.getAmount(), sender.getName(), recipient.getName());
            pause(600);
        }
    }

    // 5. Save Both Users and Transactions
    public void saveAllData() {
        saveUsersToFile();
        saveTransactionsToFile();
    }

    public void saveUsersToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(usersFile))) {
            for (User user : usersByAccountNum.values()) {
                writer.write(user.getAccountNumber() + "," +
                             user.getName() + "," +
                             user.getPassword() + "," +
                             user.getBalance());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving user data: " + e.getMessage());
        }
    }

    private void loadUsersFromFile() {
        File file = usersFile;
        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 4) {
                    String accNum = parts[0];
                    String name = parts[1];
                    String password = parts[2];
                    double balance = Double.parseDouble(parts[3]);

                    User user = new User(accNum, name, password, balance);
                    usersByAccountNum.put(accNum, user);
                    usersByName.put(name.toLowerCase(), user);

                    int num = Integer.parseInt(accNum);
                    if (num >= nextAccountNumber) {
                        nextAccountNumber = num + 1;
                    }
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error loading user data: " + e.getMessage());
        }
    }

    public void saveTransactionsToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(transactionsFile))) {
            for (User user : usersByAccountNum.values()) {
                // Iterates from bottom (oldest) to top (newest) of Stack
                for (Transaction t : user.getTransactionHistory()) {
                    writer.write(user.getAccountNumber() + "," +
                                 t.getTransactionId() + "," +
                                 t.getAmount() + "," +
                                 t.getType() + "," +
                                 t.getDate());
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.out.println("Error saving transactions: " + e.getMessage());
        }
    }

    private void loadTransactionsFromFile() {
        File file = transactionsFile;
        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 5) {
                    String accNum = parts[0];
                    String txId = parts[1];
                    double amount = Double.parseDouble(parts[2]);
                    String type = parts[3];
                    String date = parts[4];

                    User user = usersByAccountNum.get(accNum);
                    if (user != null) {
                        user.addLoadedTransaction(new Transaction(txId, amount, type, date));
                    }
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error loading transactions: " + e.getMessage());
        }
    }

    private void pause(int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
