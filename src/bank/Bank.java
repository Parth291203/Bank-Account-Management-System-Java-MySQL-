package bank;

import java.sql.*;

public class Bank {

    // Create account
    public void createAccount(int accountNumber, String owner, double balance) {
        String sql = "INSERT INTO accounts (account_number, owner, balance) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, accountNumber);
            ps.setString(2, owner);
            ps.setDouble(3, balance);
            ps.executeUpdate();

            addTransaction(accountNumber, "Account created with balance: " + balance);

            System.out.println("✅ Account created successfully for " + owner +
                    ". Account Number: " + accountNumber);
        } catch (SQLException e) {
            System.out.println("❌ Error creating account: " + e.getMessage());
        }
    }

    // Deposit
    public void deposit(int accountNumber, double amount) {
        String sql = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, amount);
            ps.setInt(2, accountNumber);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                addTransaction(accountNumber, "Deposited: " + amount);
                System.out.println("✅ " + amount + " deposited successfully.");
            } else {
                System.out.println("⚠️ Account not found!");
            }
        } catch (SQLException e) {
            System.out.println("❌ Error depositing: " + e.getMessage());
        }
    }

    // Withdraw
    public void withdraw(int accountNumber, double amount) {
        String checkSql = "SELECT balance FROM accounts WHERE account_number = ?";
        String updateSql = "UPDATE accounts SET balance = balance - ? WHERE account_number = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement checkPs = conn.prepareStatement(checkSql)) {

            checkPs.setInt(1, accountNumber);
            ResultSet rs = checkPs.executeQuery();

            if (rs.next()) {
                double balance = rs.getDouble("balance");
                if (balance >= amount) {
                    try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                        ps.setDouble(1, amount);
                        ps.setInt(2, accountNumber);
                        ps.executeUpdate();
                    }
                    addTransaction(accountNumber, "Withdrawn: " + amount);
                    System.out.println("✅ " + amount + " withdrawn successfully.");
                } else {
                    System.out.println("⚠️ Insufficient balance.");
                }
            } else {
                System.out.println("⚠️ Account not found!");
            }
        } catch (SQLException e) {
            System.out.println("❌ Error withdrawing: " + e.getMessage());
        }
    }

    // Transfer
    public void transfer(int fromAcc, int toAcc, double amount) {
        String checkSql = "SELECT balance FROM accounts WHERE account_number = ?";
        String withdrawSql = "UPDATE accounts SET balance = balance - ? WHERE account_number = ?";
        String depositSql = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
                checkPs.setInt(1, fromAcc);
                ResultSet rs = checkPs.executeQuery();

                if (rs.next() && rs.getDouble("balance") >= amount) {
                    // Withdraw from sender
                    try (PreparedStatement ps1 = conn.prepareStatement(withdrawSql)) {
                        ps1.setDouble(1, amount);
                        ps1.setInt(2, fromAcc);
                        ps1.executeUpdate();
                    }

                    // Deposit into receiver
                    try (PreparedStatement ps2 = conn.prepareStatement(depositSql)) {
                        ps2.setDouble(1, amount);
                        ps2.setInt(2, toAcc);
                        ps2.executeUpdate();
                    }

                    addTransaction(fromAcc, "Transferred " + amount + " to Account " + toAcc);
                    addTransaction(toAcc, "Received " + amount + " from Account " + fromAcc);

                    conn.commit();
                    System.out.println("✅ Transfer successful.");
                } else {
                    System.out.println("⚠️ Insufficient balance or invalid account.");
                }
            }
        } catch (SQLException e) {
            System.out.println("❌ Error transferring: " + e.getMessage());
        }
    }

    // Check balance
    public void checkBalance(int accountNumber) {
        String sql = "SELECT balance FROM accounts WHERE account_number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, accountNumber);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("💰 Balance: " + rs.getDouble("balance"));
            } else {
                System.out.println("⚠️ Account not found!");
            }
        } catch (SQLException e) {
            System.out.println("❌ Error checking balance: " + e.getMessage());
        }
    }

    // Account details
    public void getAccountDetails(int accountNumber) {
        String sql = "SELECT * FROM accounts WHERE account_number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, accountNumber);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("📌 Account Number: " + rs.getInt("account_number"));
                System.out.println("👤 Owner: " + rs.getString("owner"));
                System.out.println("💰 Balance: " + rs.getDouble("balance"));
            } else {
                System.out.println("⚠️ Account not found!");
            }
        } catch (SQLException e) {
            System.out.println("❌ Error fetching account details: " + e.getMessage());
        }
    }

    // Add transaction
    private void addTransaction(int accountNumber, String detail) {
        String sql = "INSERT INTO transactions (account_number, detail) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, accountNumber);
            ps.setString(2, detail);
            ps.executeUpdate();

        } catch (SQLException e) {
            System.out.println("❌ Error adding transaction: " + e.getMessage());
        }
    }

    // Transaction history
    public void getTransactionHistory(int accountNumber) {
        String sql = "SELECT detail, timestamp FROM transactions WHERE account_number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, accountNumber);
            ResultSet rs = ps.executeQuery();

            System.out.println("\n📜 Transaction History for Account " + accountNumber + ":");
            while (rs.next()) {
                System.out.println(rs.getTimestamp("timestamp") + " → " + rs.getString("detail"));
            }
        } catch (SQLException e) {
            System.out.println("❌ Error fetching transactions: " + e.getMessage());
        }
    }
}
