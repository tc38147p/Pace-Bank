public class TransferRequest {
    private String senderAccountNumber;
    private String recipientIdentifier; // Can be account number or name
    private double amount;

    public TransferRequest(String senderAccountNumber, String recipientIdentifier, double amount) {
        this.senderAccountNumber = senderAccountNumber;
        this.recipientIdentifier = recipientIdentifier;
        this.amount = amount;
    }

    public String getSenderAccountNumber() {
        return senderAccountNumber;
    }

    public String getRecipientIdentifier() {
        return recipientIdentifier;
    }

    public double getAmount() {
        return amount;
    }

    @Override
    public String toString() {
        return String.format("Transfer Request: $%.2f from #%s to %s", amount, senderAccountNumber, recipientIdentifier);
    }
}
