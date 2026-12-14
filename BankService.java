import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class BankService {

    // Pes formating
    public static String peso(double amount) {
        return String.format("₱%,.2f", amount);
    }

    //Create Account
    public void createAccount(String accNo, String name, double deposit) throws SQLException {
        if (name.trim().isEmpty()) {
            System.out.println("Error: Account name must not be empty.");
            return;
        }
        if (deposit < 0) {
            System.out.println("Error: Initial deposit must be 0 or more.");
            return;
        }
        if (findAccount(accNo) != null) {
            System.out.println("Error: Account number already exists.");
            return;
        }

        String sql = "INSERT INTO accounts (account_number, account_name, balance) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accNo);
            ps.setString(2, name);
            ps.setDouble(3, deposit);
            ps.executeUpdate();

            if (deposit > 0) {
                saveTransaction(conn, accNo, "DEPOSIT", deposit, deposit, null);
            }
        }
        System.out.println();
        System.out.println("Account Number: " + accNo);
        System.out.println("Account Name: " + name);
        System.out.println("Initial Deposit: " + peso(deposit));
        System.out.println("Account created successfully!");
    }

    //Inquiry
    public void checkBalance(String accNo) throws SQLException {
        Account acc = findAccount(accNo);
        if (acc == null) {
            System.out.println("Error: Account not found.");
            return;
        }
        System.out.println();
        System.out.println("Account Number: " + acc.getAccountNumber());
        System.out.println("Account Holder: " + acc.getAccountName());
        System.out.println("Current Balance: " + peso(acc.getBalance()));
    }

    // Accounts
    public void listAccounts() throws SQLException {
        String sql = "SELECT * FROM accounts ORDER BY account_number";
        int count = 0;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            System.out.printf("%-10s %-20s %15s%n", "Acct No.", "Account Holder", "Balance");
            System.out.println("-----------------------------------------------");
            while (rs.next()) {
                System.out.printf("%-10s %-20s %15s%n",
                        rs.getString("account_number"),
                        rs.getString("account_name"),
                        peso(rs.getDouble("balance")));
                count++;
            }
        }
        System.out.println("-----------------------------------------------");
        System.out.println("Total Accounts: " + count);
    }

    // Deposit
    public void deposit(String accNo, double amount) throws SQLException {
        Account acc = findAccount(accNo);
        if (acc == null) {
            System.out.println("Error: Account not found.");
            return;
        }
        if (amount <= 0) {
            System.out.println("Error: Amount must be greater than 0.");
            return;
        }

        double newBalance = acc.getBalance() + amount;
        try (Connection conn = DBConnection.getConnection()) {
            updateBalance(conn, accNo, newBalance);
            saveTransaction(conn, accNo, "DEPOSIT", amount, newBalance, null);
        }
        System.out.println();
        System.out.println("Previous Balance: " + peso(acc.getBalance()));
        System.out.println("Deposit Amount: " + peso(amount));
        System.out.println("New Balance: " + peso(newBalance));
        System.out.println("Deposit successful!");
    }

    //Withdraw
    public void withdraw(String accNo, double amount) throws SQLException {
        Account acc = findAccount(accNo);
        if (acc == null) {
            System.out.println("Error: Account not found.");
            return;
        }
        if (amount <= 0) {
            System.out.println("Error: Amount must be greater than 0.");
            return;
        }
        if (amount > acc.getBalance()) {
            System.out.println("Error: Insufficient balance.");
            return;
        }

        double newBalance = acc.getBalance() - amount;
        try (Connection conn = DBConnection.getConnection()) {
            updateBalance(conn, accNo, newBalance);
            saveTransaction(conn, accNo, "WITHDRAW", amount, newBalance, null);
        }
        System.out.println();
        System.out.println("Previous Balance: " + peso(acc.getBalance()));
        System.out.println("Withdrawal Amount: " + peso(amount));
        System.out.println("New Balance: " + peso(newBalance));
        System.out.println("Withdrawal successful!");
    }

    //Transfer
    public void transfer(String fromAcc, String toAcc, double amount) throws SQLException {
        Account from = findAccount(fromAcc);
        Account to = findAccount(toAcc);

        if (from == null || to == null) {
            System.out.println("Error: Account not found.");
            return;
        }
        if (fromAcc.equals(toAcc)) {
            System.out.println("Error: Cannot transfer to the same account.");
            return;
        }
        if (amount <= 0) {
            System.out.println("Error: Amount must be greater than 0.");
            return;
        }
        if (amount > from.getBalance()) {
            System.out.println("Error: Insufficient balance.");
            return;
        }

        Connection conn = DBConnection.getConnection();
        try {
            conn.setAutoCommit(false);   // start transaction

            double fromNew = from.getBalance() - amount;
            double toNew = to.getBalance() + amount;

            updateBalance(conn, fromAcc, fromNew);
            updateBalance(conn, toAcc, toNew);
            saveTransaction(conn, fromAcc, "TRANSFER", amount, fromNew, toAcc);
            saveTransaction(conn, toAcc, "TRANSFER", amount, toNew, fromAcc);

            conn.commit();               // save all changes
            System.out.println();
            System.out.println("From Account: " + fromAcc);
            System.out.println("To Account: " + toAcc);
            System.out.println("Amount: " + peso(amount));
            System.out.println("Transfer successful!");
        } catch (SQLException e) {
            conn.rollback();             // cancel all changes
            System.out.println("Error: Transfer failed.");
        } finally {
            conn.close();
        }
    }

    // History
    public void showHistory(String accNo) throws SQLException {
        if (findAccount(accNo) == null) {
            System.out.println("Error: Account not found.");
            return;
        }

        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE account_number = ? ORDER BY id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accNo);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Transaction(
                        rs.getString("transaction_reference"),
                        rs.getString("account_number"),
                        rs.getString("transaction_type"),
                        rs.getDouble("amount"),
                        rs.getDouble("balance"),
                        rs.getString("reference_account"),
                        rs.getTimestamp("created_at")));
            }
        }

        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        System.out.println();
        System.out.printf("%-9s %-9s %12s %-17s %-8s %12s%n",
                "Ref", "Type", "Amount", "Date", "Ref Acct", "Balance");
        System.out.println("-------------------------------------------------------------------------");
        for (Transaction t : list) {
            String refAcc = (t.getReferenceAccount() == null) ? "-" : t.getReferenceAccount();
            System.out.printf("%-9s %-9s %12s %-17s %-8s %12s%n",
                    t.getReference(), t.getType(), peso(t.getAmount()),
                    fmt.format(t.getCreatedAt()), refAcc, peso(t.getBalance()));
        }
    }

    // Help?

    private Account findAccount(String accNo) throws SQLException {
        String sql = "SELECT * FROM accounts WHERE account_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accNo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Account(rs.getString("account_number"),
                        rs.getString("account_name"),
                        rs.getDouble("balance"));
            }
        }
        return null;
    }

    private void updateBalance(Connection conn, String accNo, double balance) throws SQLException {
        String sql = "UPDATE accounts SET balance = ? WHERE account_number = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, balance);
            ps.setString(2, accNo);
            ps.executeUpdate();
        }
    }

    private void saveTransaction(Connection conn, String accNo, String type, double amount,
                                 double balance, String refAccount) throws SQLException {
        // Make a reference like TXN-001, TXN-002, ...
        String ref = "TXN-001";
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM transactions");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                ref = String.format("TXN-%03d", rs.getInt(1) + 1);
            }
        }

        String sql = "INSERT INTO transactions (transaction_reference, account_number, "
                + "transaction_type, amount, balance, reference_account) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ref);
            ps.setString(2, accNo);
            ps.setString(3, type);
            ps.setDouble(4, amount);
            ps.setDouble(5, balance);
            ps.setString(6, refAccount);
            ps.executeUpdate();
        }
    }
}
