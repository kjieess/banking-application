import java.sql.Timestamp;

public class Transaction {
    private String reference;
    private String accountNumber;
    private String type;
    private double amount;
    private double balance;
    private String referenceAccount;
    private Timestamp createdAt;

    public Transaction(String reference, String accountNumber, String type, double amount,
                       double balance, String referenceAccount, Timestamp createdAt) {
        this.reference = reference;
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.balance = balance;
        this.referenceAccount = referenceAccount;
        this.createdAt = createdAt;
    }

    public String getReference() { return reference; }
    public String getAccountNumber() { return accountNumber; }
    public String getType() { return type; }
    public double getAmount() { return amount; }
    public double getBalance() { return balance; }
    public String getReferenceAccount() { return referenceAccount; }
    public Timestamp getCreatedAt() { return createdAt; }
}
