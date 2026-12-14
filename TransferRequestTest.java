import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class TransferRequestTest {
    @Test // test 3 variables stored and retrieved correctly
    public void testTransferRequestConstructorAndGetters() {
        TransferRequest transferRequest = new TransferRequest("1001", "Tyler", 50.0);
        
        assertEquals("1001", transferRequest.getSenderAccountNumber());
        assertEquals("Tyler", transferRequest.getRecipientIdentifier());
        assertEquals(50.0, transferRequest.getAmount());
    }

    @Test // test toString method returns correct string representation of transfer request
    public void testTransferRequestToString() {
        TransferRequest transferRequest = new TransferRequest("1001", "Tyler", 50.0);

        String expected = "Transfer Request: $50.00 from #1001 to Tyler";

        assertEquals(expected, transferRequest.toString());
    }
}
