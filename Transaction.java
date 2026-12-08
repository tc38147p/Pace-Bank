public class Transaction {
    private String transactionId;
    private double amount;
    private String type;
    private String date;

    public Transaction(String transactionId, double amount, String type, String date) {
        this.transactionId = transactionId;
        this.amount = amount;
        this.type = type;
        this.date = date;   
    }

    public String getTransactionId() {
        return transactionId;
    }

    public double getAmount() {
        return amount;
    }

    public String getDate() {
        return date;
    }

    public String getType() {
        return type;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s: $%.2f (ID: %s)", date, type, amount, transactionId);
    }
}
