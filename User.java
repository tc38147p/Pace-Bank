import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import java.util.UUID;

public class User {
    private String accountNumber;
    private String name;
    private String password;
    private double balance;
    private Stack<Transaction> transactionHistory;

    public User(String accountNumber, String name, String password) {
        this(accountNumber, name, password, 0.0);
    }

    public User(String accountNumber, String name, String password, double balance) {
        this.accountNumber = accountNumber;
        this.name = name;
        this.password = password;
        this.balance = balance;
        this.transactionHistory = new Stack<>();
    }

    public boolean checkPassword(String inputPassword) {
        return this.password.equals(inputPassword);
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            System.out.println("Deposit amount must be positive.");
            return;
        }
        balance += amount;
        recordTransaction(amount, "DEPOSIT");
        System.out.printf("Deposited $%.2f. New Balance: $%.2f%n", amount, balance);
    }

    public boolean withdraw(double amount) {
        if (amount <= 0) {
            System.out.println("Withdrawal amount must be positive.");
            return false;
        }
        if (amount > balance) {
            System.out.println("Insufficient funds.");
            return false;
        }
        balance -= amount;
        recordTransaction(amount, "WITHDRAWAL");
        System.out.printf("Withdrew $%.2f. New Balance: $%.2f%n", amount, balance);
        return true;
    }

    public void recordTransaction(double amount, String type) {
        String id = UUID.randomUUID().toString().substring(0, 8);
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        transactionHistory.push(new Transaction(id, amount, type, date));
    }

    // Used when reloading history from transactions.txt
    public void addLoadedTransaction(Transaction transaction) {
        transactionHistory.push(transaction);
    }

    public void printRecentTransactions() {
        if (transactionHistory.isEmpty()) {
            System.out.println("No transactions yet.");
            return;
        }
        System.out.println("\n--- Recent Transactions (Newest First) ---");
        for (int i = transactionHistory.size() - 1; i >= 0; i--) {
            System.out.println(transactionHistory.get(i));
        }
    }

    // --- SORTING ALGORITHM (MERGE SORT) ---
    public void printSortedTransactions(boolean sortByAmount) {
        if (transactionHistory.isEmpty()) {
            System.out.println("No transactions to sort.");
            return;
        }

        List<Transaction> list = new ArrayList<>(transactionHistory);
        List<Transaction> sorted = mergeSort(list, sortByAmount);

        System.out.println(sortByAmount
                ? "\n--- Transactions Sorted by Amount (Low -> High) ---"
                : "\n--- Transactions Sorted by Date (Oldest -> Newest) ---");

        for (Transaction t : sorted) {
            System.out.println(t);
        }
    }

    private List<Transaction> mergeSort(List<Transaction> list, boolean sortByAmount) {
        if (list.size() <= 1) {
            return list;
        }

        int mid = list.size() / 2;
        List<Transaction> left = mergeSort(new ArrayList<>(list.subList(0, mid)), sortByAmount);
        List<Transaction> right = mergeSort(new ArrayList<>(list.subList(mid, list.size())), sortByAmount);

        return merge(left, right, sortByAmount);
    }

    private List<Transaction> merge(List<Transaction> left, List<Transaction> right, boolean sortByAmount) {
        List<Transaction> merged = new ArrayList<>();
        int i = 0, j = 0;

        while (i < left.size() && j < right.size()) {
            boolean leftComesFirst;
            if (sortByAmount) {
                leftComesFirst = left.get(i).getAmount() <= right.get(j).getAmount();
            } else {
                leftComesFirst = left.get(i).getDate().compareTo(right.get(j).getDate()) <= 0;
            }

            if (leftComesFirst) {
                merged.add(left.get(i++));
            } else {
                merged.add(right.get(j++));
            }
        }

        while (i < left.size()) merged.add(left.get(i++));
        while (j < right.size()) merged.add(right.get(j++));

        return merged;
    }

    public Stack<Transaction> getTransactionHistory() { return transactionHistory; }
    public String getAccountNumber() { return accountNumber; }
    public String getName() { return name; }
    public String getPassword() { return password; }
    public double getBalance() { return balance; }
}
