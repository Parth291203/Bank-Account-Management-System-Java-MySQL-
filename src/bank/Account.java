package bank;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Account {
    private int accountNumber;  // matches SQL column: account_number
    private String owner;       // matches SQL column: owner
    private double balance;     // matches SQL column: balance

    public Account(int accountNumber, String owner, double balance) {
        this.accountNumber = accountNumber;
        this.owner = owner;
        this.balance = balance;

        // Save new account into DB
        saveToDatabase();
    }

    // Save account to database
    private void saveToDatabase() {
        String sql = "INSERT INTO accounts (account_number, owner, balance) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, accountNumber);
            stmt.setString(2, owner);
            stmt.setDouble(3, balance);

            stmt.executeUpdate();
            System.out.println("✅ Account saved to database!");

        } catch (SQLException e) {
            System.out.println("❌ Error saving account!");
            e.printStackTrace();
        }
    }

    // Deposit money
    public void deposit(double amount) {
        balance += amount;
        updateBalanceInDatabase();
        addTransaction("Deposited " + amount);
        System.out.println(amount + " deposited. New Balance: " + balance);
    }

    // Withdraw money
    public void withdraw(double amount) {
        if (balance >= amount) {
            balance -= amount;
            updateBalanceInDatabase();
            addTransaction("Withdrew " + amount);
            System.out.println(amount + " withdrawn. New Balance: " + balance);
        } else {
            System.out.println("❌ Insufficient funds!");
        }
    }

    // Insert transaction into DB
    private void addTransaction(String detail) {
        String sql = "INSERT INTO transactions (account_number, detail) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, accountNumber);
            stmt.setString(2, detail);
            stmt.executeUpdate();

            System.out.println("✅ Transaction recorded: " + detail);

        } catch (SQLException e) {
            System.out.println("❌ Error inserting transaction!");
            e.printStackTrace();
        }
    }

    // Update balance in DB
    private void updateBalanceInDatabase() {
        String sql = "UPDATE accounts SET balance = ? WHERE account_number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDouble(1, balance);
            stmt.setInt(2, accountNumber);
            stmt.executeUpdate();

            System.out.println("✅ Balance updated in database!");

        } catch (SQLException e) {
            System.out.println("❌ Error updating balance!");
            e.printStackTrace();
        }
    }

    // Fetch account from DB by account_number
    public static void fetchAccount(int accountNumber) {
        String sql = "SELECT * FROM accounts WHERE account_number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, accountNumber);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                System.out.println("📌 Account Found: ID=" + rs.getInt("account_number")
                        + ", Owner=" + rs.getString("owner")
                        + ", Balance=" + rs.getDouble("balance"));
            } else {
                System.out.println("⚠️ Account not found!");
            }

        } catch (SQLException e) {
            System.out.println("❌ Error fetching account!");
            e.printStackTrace();
        }
    }

    // Getters (Optional, useful for Main.java)
    public int getAccountNumber() {
        return accountNumber;
    }

    public String getOwner() {
        return owner;
    }

    public double getBalance() {
        return balance;
    }
}
