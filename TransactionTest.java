import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class TransactionTest {
    @Test // Test the constructor and getter method so that all four pieces of info are stored and 
    // */ retrieved correctly when creating a transaction
    public void testTransactionConstructorAndGetters() {
        Transaction transaction = new Transaction("TX1001", 100.0, "Deposit", "2024-12-13 10:00:00");
        
        assertEquals("TX1001", transaction.getTransactionId());
        assertEquals(100.0, transaction.getAmount());
        assertEquals("Deposit", transaction.getType());
        assertEquals("2024-12-13 10:00:00", transaction.getDate());
    }

    @Test // Test the toString method to ensure it returns the correct string representation of the transaction
    public void testTransactionToString() {

        Transaction transaction = new Transaction( "TX1002", 50.0, "WITHDRAWAL", "2026-12-13 10:00:00");

        String expected = "[2026-12-13 10:00:00] WITHDRAWAL: $50.00 (ID: TX1002)";

        assertEquals(expected, transaction.toString());

    }

    
}
