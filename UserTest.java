import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class UserTest {
    
    private User user;

    @BeforeEach // Instead of repeatedly creating a new User inside every test, J
    // Unit automatically runs setUp() before each test
    public void setUp() {
        user = new User("1001", "Daniel", "demo123");
    }

    @Test // Test new account constructor and getter methods to ensure all three pieces of info are stored and retrieved correctly
    public void testNewAccount() {

        assertEquals("1001", user.getAccountNumber());
        assertEquals("Daniel", user.getName());
        assertEquals("demo123", user.getPassword());
        assertEquals(0.0, user.getBalance());
        assertTrue(user.getTransactionHistory().isEmpty());
    }

    @Test // Test existing account constructor and getter methods to ensure all four pieces of info are stored and retrieved correctly
    public void testExistingAccount() {

        User existingUser = new User("1002", "Tyler", "demo456", 500.0);

        assertEquals("1002", existingUser.getAccountNumber());
        assertEquals("Tyler", existingUser.getName());
        assertEquals("demo456", existingUser.getPassword());
        assertEquals(500.0, existingUser.getBalance(), 0.001);
        assertTrue(existingUser.getTransactionHistory().isEmpty());
    }
    // We want to make sure that an existing customer with $500 balance doesnt
    // accidentally start with $0 in their account when its reconstructed

    @Test //checkPassword method returns true for correct password and false for incorrect password
    public void testCheckPassword() {
        assertTrue(user.checkPassword("demo123"));
        assertFalse(user.checkPassword("wrongpassword"));
        assertFalse(user.checkPassword("DEMO123"));
        assertFalse(user.checkPassword(""));
    }

    // testing correct, incorrect, case-sens, and empty passwords ^^^

    @Test // deposit() method correctly updates the balance and adds a transaction to the history
    public void testDeposit() {
        user.deposit(100.0);
        user.deposit(50.0);

        assertEquals(150.0, user.getBalance(), 0.001);

        assertEquals(2, user.getTransactionHistory().size());

        Transaction latest = user.getTransactionHistory().peek();

        assertEquals(50.0, latest.getAmount(), 0.001);
        assertEquals("DEPOSIT", latest.getType());
    }

    @Test // Invalid deposits, Grouped because zero and negative amounts, should both be rejected
    public void testInvalidDeposit() {

        user.deposit(100.0);

        user.deposit(0.0);
        user.deposit(-50.0);

        assertEquals(100.0, user.getBalance(), 0.001);
        assertEquals(1, user.getTransactionHistory().size());
    }

    @Test // returns true when successful and false when rejected
    public void testWithdraw() {
        user.deposit(100.0);

        assertTrue(user.withdraw(40.0));

        assertEquals(60.0, user.getBalance(), 0.001);
        assertEquals(2, user.getTransactionHistory().size());

        Transaction latest = user.getTransactionHistory().peek();

        assertEquals(40.0, latest.getAmount(), 0.001);
        assertEquals("WITHDRAWAL", latest.getType());
    }

    @Test // test that withdraw() method correctly rejects withdrawals that exceed the current balance
    public void testInsufficientFunds() {

        user.deposit(100.0);

        assertFalse(user.withdraw(150.0));

        assertEquals(100.0, user.getBalance(), 0.001);
        assertEquals(1, user.getTransactionHistory().size());

    }

    @Test // without this validation, withdrawing a negative amount could actually increase the customers balance
    public void testInvalidWithdrawal() {
        user.deposit(100.0);

        assertFalse(user.withdraw(-50.0));
        assertFalse(user.withdraw(0.0));

        assertEquals(100.0, user.getBalance(), 0.001);
        assertEquals(1, user.getTransactionHistory().size());
    }

    @Test // boundary test, withdrawing exactly the amount available should succeed, withdrawing anything greater should fail
    public void testWithdrawEntireBalance() {

        user.deposit(100.0);

        assertTrue(user.withdraw(100.0));

        assertEquals(0.0, user.getBalance(), 0.001);
        assertEquals(2, user.getTransactionHistory().size());
    }

    @Test // testing recordTransaction() method to ensure it correctly adds a transaction to the user's history
    public void testRecordTransactionAndStack() {

        user.recordTransaction(100.0, "DEPOSIT");
        user.recordTransaction(20.0, "WITHDRAWAL");
        user.recordTransaction(50.0, "DEPOSIT");

        assertEquals(3, user.getTransactionHistory().size());

        Transaction latest = user.getTransactionHistory().peek();

        assertEquals(50.0, latest.getAmount(), 0.001);
        assertEquals("DEPOSIT", latest.getType());

        assertEquals(8, latest.getTransactionId().length());
        assertNotNull(latest.getDate());

        assertEquals(20.0, user.getTransactionHistory().get(1).getAmount(), 0.001);
        assertEquals(100.0, user.getTransactionHistory().get(0).getAmount(), 0.001);


    }

    @Test // addLoadedTransaction() method correctly adds a transaction to the user's history
    public void testAddLoadedTransaction() {
        Transaction loadedTransaction = new Transaction("TX1001", 200.0, "DEPOSIT", "2024-12-13 10:00:00");
        user.addLoadedTransaction(loadedTransaction);

        assertEquals(1, user.getTransactionHistory().size());

        assertSame(loadedTransaction, user.getTransactionHistory().peek());

        assertEquals(0.0, user.getBalance(), 0.001);

    }

    // assertSame() checks that the stack contains the exact same object we inserted

    // helper methods to test printed output
    private String captureOutput(Runnable action) {

        // Stores printed text
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream original = System.out;
        try {
            System.setOut(new PrintStream(output)); // redirected terminal output
            
            action.run(); //executes the method being tested
            
            return output.toString().trim(); // returns capture text
        } finally { // restores normal terminal output
            System.setOut(original);
        }
    }

    // Checks that both pieces of text exist and that the first appears before the second
    private void assertOutputOrder(String output, String first, String second) {
        assertTrue(output.contains(first));
        assertTrue(output.contains(second));


        assertTrue(output.indexOf(first) < output.indexOf(second));
    }

    @Test // test printRecentTransactions() method to ensure it correctly prints the last 5 transactions in reverse chronological order
    public void testRecentTransactions() {

        user.addLoadedTransaction(new Transaction("TX1001", 100.0, "DEPOSIT", "2026-12-13 10:00:00"));
        
        user.addLoadedTransaction(new Transaction("TX1002", 20.0, "WITHDRAWAL", "2026-12-13 11:00:00"));

        user.addLoadedTransaction(new Transaction("TX1003", 50.0, "DEPOSIT", "2026-12-13 12:00:00"));

        String output = captureOutput(() -> user.printRecentTransactions());

        assertOutputOrder(output, "TX1003", "TX1002");
        assertOutputOrder(output, "TX1002", "TX1001");

        assertEquals(3, user.getTransactionHistory().size());
    }

    @Test // Merge Sort by amount
    public void testSortByAmount() {
        user.addLoadedTransaction(new Transaction("TX1001", 100.0, "DEPOSIT", "2026-12-13 10:00:00"));

        user.addLoadedTransaction(new Transaction("TX1002", 20.0, "WITHDRAWAL", "2026-12-13 11:00:00"));

        user.addLoadedTransaction(new Transaction("TX1003", 50.0, "DEPOSIT", "2026-12-13 12:00:00"));

        String output = captureOutput(() -> user.printSortedTransactions(true));

        assertOutputOrder(output, "TX1002", "TX1003");
        assertOutputOrder(output, "TX1003", "TX1001");

        assertEquals(3, user.getTransactionHistory().size());

        assertEquals(3, user.getTransactionHistory().size());

        assertEquals("TX1001", user.getTransactionHistory().get(0).getTransactionId());
        assertEquals("TX1002", user.getTransactionHistory().get(1).getTransactionId());
        assertEquals("TX1003", user.getTransactionHistory().get(2).getTransactionId());
    }

    @Test // Merge Sort by date
    public void testSortByDate() {
        user.addLoadedTransaction(new Transaction("TX1001", 100.0, "DEPOSIT", "2026-12-13 10:00:00"));
        user.addLoadedTransaction(new Transaction("TX1002", 20.0, "WITHDRAWAL", "2026-12-13 11:00:00"));
        user.addLoadedTransaction(new Transaction("TX1003", 50.0, "DEPOSIT", "2026-12-13 12:00:00"));

        String output = captureOutput(() -> user.printSortedTransactions(false));

        assertOutputOrder(output, "TX1001", "TX1002");
        assertOutputOrder(output, "TX1002", "TX1003");

        assertEquals(3, user.getTransactionHistory().size());

        assertEquals("TX1001", user.getTransactionHistory().get(0).getTransactionId());
        assertEquals("TX1002", user.getTransactionHistory().get(1).getTransactionId());
        assertEquals("TX1003", user.getTransactionHistory().get(2).getTransactionId());
        
    }

    @Test // test Merge sort with equal amounts
    public void testSortEqualAmounts() {

        user.addLoadedTransaction(new Transaction("TX1001", 50.0, "DEPOSIT", "2026-12-13 10:00:00"));

        user.addLoadedTransaction(new Transaction("TX1002", 20.0, "DEPOSIT", "2026-12-13 11:00:00"));

        user.addLoadedTransaction(new Transaction("TX1003", 50.0, "DEPOSIT", "2026-12-13 12:00:00"));

        String output = captureOutput(() -> user.printSortedTransactions(true));

        assertOutputOrder(output, "TX1002", "TX1001");
        assertOutputOrder(output, "TX1001", "TX1003");
    }

    @Test // boundary cases for displaying and sorting transactions when there are fewer than 5 transactions
    public void testEmptyAndSingleTransactionHistory() {

        String outputEmpty = captureOutput(() -> user.printRecentTransactions());
        assertTrue(outputEmpty.contains("No transactions yet."));

        user.addLoadedTransaction(new Transaction("TX1001", 100.0, "DEPOSIT", "2026-12-13 10:00:00"));

        String singleSorted = captureOutput(() -> user.printRecentTransactions());
        assertTrue(singleSorted.contains("TX1001"));

        assertEquals(1, user.getTransactionHistory().size());
    }

}