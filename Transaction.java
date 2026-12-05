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
}
//2