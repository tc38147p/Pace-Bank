import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.nio.file.Files;

public class BankSystemTest {

    @TempDir // JUnit creates a temporary directory for testing and cleans up afterward
    Path testDirectory;

    private BankSystem bank;

    @BeforeEach // Every tests gets a fresh banking system without using your actual customer records
    public void setUp() {
        bank = new BankSystem(testDirectory);
    }

    @Test // test whether account creation sucessfully generates account numbers and stores user in both HashMaps
    public void testCreateAccountAndFindUser() {

        User first = bank.createAccount("Daniel", "demo123");
        User second = bank.createAccount("Tyler", "demo456");

        assertNotNull(first);
        assertNotNull(second);

        assertEquals("1001", first.getAccountNumber());
        assertEquals("1002", second.getAccountNumber());

        assertEquals(0.0, first.getBalance(), 0.001);

        assertSame(first, bank.findUser("1001"));  // verifying both HashMaps
        assertSame(first, bank.findUser("Daniel"));
        assertSame(first, bank.findUser("DANIEL"));

        assertSame(second, bank.findUser("1002"));
        assertSame(second, bank.findUser("Tyler"));

        assertNull(bank.findUser("Unknown"));
    }

    @Test // make sure no duplicate names are rejected regardless of capitalization, the orignal account remains unchanged,
    // and rejected registrations do not consume account numbers
    public void testDuplicateAccount() {

        User original = bank.createAccount("Daniel", "demo123");

        assertNull(bank.createAccount("Daniel", "different"));
        assertNull(bank.createAccount("DANIEL", "different"));

        assertSame(original, bank.findUser("Daniel"));

        User second = bank.createAccount("Tyler", "demo456");

        assertEquals("1002", second.getAccountNumber());

    }

    @Test // Users can log in using either account num/name verification
    public void testSucessfulLogin() {

        User user = bank.createAccount("Daniel", "demo123");

        assertSame(user, bank.login("Daniel", "demo123"));

        assertSame(user, bank.login("DANIEL", "demo123"));

        assertSame(user, bank.login("1001", "demo123"));
    }

    @Test // Invalid login
    public void testInvalidLogin() {

        bank.createAccount("Daniel", "demo123");
        assertNull(bank.login("Daniel", "wrongPassword"));

        assertNull(bank.login("1001", "wrongPassword"));

        assertNull(bank.login("Unknown", "demo123"));

        assertNull(bank.login("9999", "demo123"));

        assertNull(bank.login("Daniel", ""));
    }

    @Test //queueTransfer() and processTransfers() 
    // verify that queuing a transfer does nto immediately change the customers balance, only processing queue should move the money
    public void testSuccessfulTransfer() {
        User sender = bank.createAccount("Daniel", "demo123");
        User recipient = bank.createAccount("Tyler", "demo456");

        sender.deposit(100.0);

        bank.queueTransfer(sender.getAccountNumber(), recipient.getName(), 30.0);

        // Queueing alone shouldn't move any money
        assertEquals(100.0, sender.getBalance(), 0.001);
        assertEquals(0.0, recipient.getBalance(), 0.001);

        bank.processTransfers();

        // Processing should move the money
        assertEquals(70.0, sender.getBalance(), 0.001);
        assertEquals(30.0, recipient.getBalance(), 0.001);

        assertEquals(2, sender.getTransactionHistory().size());
        assertEquals(1, recipient.getTransactionHistory().size());

        assertEquals("WITHDRAWAL", sender.getTransactionHistory().peek().getType());
        assertEquals("DEPOSIT", recipient.getTransactionHistory().peek().getType());

        assertEquals(30.0, sender.getTransactionHistory().peek().getAmount(), 0.001);
        assertEquals(30.0, recipient.getTransactionHistory().peek().getAmount(), 0.001);

    }

    @Test // FIFO Queue ordering
    // If the program incorrectly proccessed the $50 request first, Tyler woulndt recieve his $80 and our test would fail
    public void testFIFOTransferQueue() {
        User sender = bank.createAccount("Dan", "demo123");

        User first = bank.createAccount("Tyler", "demo456");

        User second = bank.createAccount("Alex", "demo789");

        sender.deposit(100.0);

        bank.queueTransfer(sender.getAccountNumber(), first.getAccountNumber(), 80.0);

        bank.queueTransfer(sender.getAccountNumber(), second.getAccountNumber(), 50.0);
    }

    @Test // Insufficient funds
    public void testTransferInsufficientFunds() {

        User sender = bank.createAccount("Dan", "demo123");

        User recipient = bank.createAccount("Tyler", "demo456");

        sender.deposit(100.0);

        bank.queueTransfer(sender.getAccountNumber(), recipient.getAccountNumber(), 150.0);

        bank.processTransfers();

        assertEquals(100.0, sender.getBalance(), 0.001);

        assertEquals(0.0, recipient.getBalance(), 0.001);

        assertEquals(1, sender.getTransactionHistory().size());

        assertTrue(recipient.getTransactionHistory().isEmpty());
    }

    // Invalid Transfer amounts test
    @Test
    public void testInvalidTransferAmounts() {

        User sender = bank.createAccount("Daniel", "demo123");

        User recipient = bank.createAccount("Tyler", "demo456");

        sender.deposit(100.0);

        bank.queueTransfer(
            sender.getAccountNumber(),
            recipient.getAccountNumber(),
            -50.0
        );

        bank.queueTransfer(
            sender.getAccountNumber(),
            recipient.getAccountNumber(),
            0.0
        );

    bank.processTransfers();

        assertEquals(100.0, sender.getBalance(), 0.001);

        assertEquals(0.0, recipient.getBalance(), 0.001);

        assertEquals(1, sender.getTransactionHistory().size());

        assertTrue(recipient.getTransactionHistory().isEmpty());
    }


    @Test // Nonexistent sender or recipient
    public void testInvalidTransferAccounts() {

        User sender = bank.createAccount("Dan", "demo123");

        User recipient = bank.createAccount("Tyler", "demo456");

        sender.deposit(100.0);

        // Recipient does not exist
        bank.queueTransfer(sender.getAccountNumber(), "Unknown", 30.0);

        // Sender does not exist
        bank.queueTransfer("9999", recipient.getAccountNumber(), 30.0);

        assertEquals(100.0, sender.getBalance(), 0.001);

        assertEquals(0.0, recipient.getBalance(), 0.001);

        assertEquals(1, sender.getTransactionHistory().size());

        assertTrue(recipient.getTransactionHistory().isEmpty());

    }

    @Test // Transfering money to yourself
    public void testTransferToSelf() {

        User user = bank.createAccount("Daniel", "demo123");

        user.deposit(100.0);

        bank.queueTransfer(user.getAccountNumber(), user.getAccountNumber(), 50.0);

        bank.processTransfers();

        assertEquals(100.0, user.getBalance(), 0.001);

        assertEquals(1, user.getTransactionHistory().size());
    }

    @Test // Same transfer doesn't execute twice...queue becomes empty after processing
    public void testTransferNotProcessedTwice() {
        User sender = bank.createAccount("Dan", "demo123");
        User recipient = bank.createAccount("Tyler", "demo456");

        sender.deposit(100.0);

        bank.queueTransfer(sender.getAccountNumber(), recipient.getAccountNumber(), 30.0);

        bank.processTransfers();

        assertEquals(70.0, sender.getBalance(), 0.001);
        assertEquals(30.0, recipient.getBalance(), 0.001);

        // Attempt to process the same queue again
        bank.processTransfers();
        assertEquals(70.0, sender.getBalance(), 0.001);
        assertEquals(30.0, recipient.getBalance(), 0.001);

        assertEquals(2, sender.getTransactionHistory().size());
        assertEquals(1, recipient.getTransactionHistory().size());


    }

    @Test // Saving and loading accounts and transactions
    public void testSaveAndLoadDate() {
        User user = bank.createAccount("Daniel", "demo123");

        user.deposit(200.0);
        user.withdraw(50.0);

        bank.saveAllData();

        assertTrue(Files.exists(testDirectory.resolve("transactions.txt")));

        // Simulate restarting app
        BankSystem reloadedBank = new BankSystem(testDirectory);

        User loadedUser = reloadedBank.findUser("1001");

        assertNotNull(loadedUser);

        assertEquals("Daniel", loadedUser.getName());
        assertEquals("demo123", loadedUser.getPassword());

        assertEquals(150.0, loadedUser.getBalance(), 0.001);
        assertEquals(2, loadedUser.getTransactionHistory().size());

        Transaction first = loadedUser.getTransactionHistory().get(0);
        Transaction latest = loadedUser.getTransactionHistory().peek();

        assertEquals("DEPOSIT", first.getType());
        assertEquals(200.0, first.getAmount(), 0.001);

        assertEquals("WITHDRAWAL", latest.getType());
        assertEquals(50.0, latest.getAmount(), 0.001);

        assertEquals(user.getTransactionHistory().peek().getTransactionId(),latest.getTransactionId());
        assertEquals(user.getTransactionHistory().peek().getDate(),latest.getDate());

        assertSame(loadedUser, reloadedBank.login("Daniel", "demo123"));
    }

    @Test // Account numbering after restarting
    public void testAccountNumbersAfterRestart() {

        User first = bank.createAccount("Daniel", "demo123");

        User second = bank.createAccount("Tyler", "demo456");

        assertEquals("1001", first.getAccountNumber());

        assertEquals("1002", second.getAccountNumber());

        bank.saveAllData();

        BankSystem reloadedBank = new BankSystem(testDirectory);

        User third = reloadedBank.createAccount("Alex", "demo789");

        assertEquals("1003", third.getAccountNumber());

        assertEquals("Daniel", reloadedBank.findUser("1001").getName());

        assertEquals("Tyler", reloadedBank.findUser("1002").getName());
        assertEquals("Alex", reloadedBank.findUser("1003").getName());

    }
}