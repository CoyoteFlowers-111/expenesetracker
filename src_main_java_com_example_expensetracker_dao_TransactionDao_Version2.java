package com.example.expensetracker.dao;

import com.example.expensetracker.model.Transaction;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for Transaction CRUD operations against an embedded SQLite database.
 *
 * DB file location: ${user.home}/.expensetracker/transactions.db
 *
 * Responsibilities:
 * - Provide connection
 * - Create table if not exists on startup
 * - CRUD operations: insert, update, delete, list all
 */
public class TransactionDao {

    private static final String DB_DIR = System.getProperty("user.home") + File.separator + ".expensetracker";
    private static final String DB_FILE = DB_DIR + File.separator + "transactions.db";
    private static final String JDBC_URL = "jdbc:sqlite:" + DB_FILE;

    // SQL for table creation
    private static final String CREATE_TABLE_SQL = """
            CREATE TABLE IF NOT EXISTS transactions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                type TEXT CHECK( type IN ('Expense','Income') ) NOT NULL,
                amount REAL NOT NULL,
                date TEXT NOT NULL,
                category TEXT,
                note TEXT
            );
            """;

    /**
     * Ensures database file and table exist. Call on application startup.
     */
    public static void createTableIfNotExists() throws SQLException {
        try {
            // Ensure directory exists
            Path dir = Paths.get(DB_DIR);
            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
            }
        } catch (Exception e) {
            throw new SQLException("Failed to create DB directory: " + e.getMessage(), e);
        }

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(CREATE_TABLE_SQL);
        }
    }

    /**
     * Obtain a connection to the SQLite DB.
     */
    public static Connection getConnection() throws SQLException {
        // SQLite driver auto-registers in modern drivers, but keep simple.
        return DriverManager.getConnection(JDBC_URL);
    }

    /**
     * Insert a new transaction. If successful, sets the generated id into the transaction and returns it.
     */
    public static int insertTransaction(Transaction t) throws SQLException {
        String sql = "INSERT INTO transactions (type, amount, date, category, note) VALUES (?, ?, ?, ?, ?);";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, t.getType());
            ps.setDouble(2, t.getAmount());
            ps.setString(3, t.getDate());
            ps.setString(4, t.getCategory());
            ps.setString(5, t.getNote());
            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new SQLException("Inserting transaction failed, no rows affected.");
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    t.setId(id);
                    return id;
                } else {
                    throw new SQLException("Inserting transaction failed, no ID obtained.");
                }
            }
        }
    }

    /**
     * Update an existing transaction. Returns number of rows updated (should be 1).
     */
    public static int updateTransaction(Transaction t) throws SQLException {
        String sql = "UPDATE transactions SET type = ?, amount = ?, date = ?, category = ?, note = ? WHERE id = ?;";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getType());
            ps.setDouble(2, t.getAmount());
            ps.setString(3, t.getDate());
            ps.setString(4, t.getCategory());
            ps.setString(5, t.getNote());
            ps.setInt(6, t.getId());
            return ps.executeUpdate();
        }
    }

    /**
     * Delete by id. Returns number of rows deleted.
     */
    public static int deleteTransaction(int id) throws SQLException {
        String sql = "DELETE FROM transactions WHERE id = ?;";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

    /**
     * Retrieve all transactions ordered by date descending, then id desc.
     */
    public static List<Transaction> getAllTransactions() throws SQLException {
        String sql = "SELECT id, type, amount, date, category, note FROM transactions ORDER BY date DESC, id DESC;";
        List<Transaction> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Transaction t = new Transaction(
                        rs.getInt("id"),
                        rs.getString("type"),
                        rs.getDouble("amount"),
                        rs.getString("date"),
                        rs.getString("category"),
                        rs.getString("note")
                );
                list.add(t);
            }
        }
        return list;
    }

    /**
     * Convenience: sums for a given month (year-month) separated by type.
     * yearMonth format: "yyyy-MM"
     */
    public static double sumAmountForMonth(String yearMonth, String type) throws SQLException {
        String sql = "SELECT SUM(amount) as total FROM transactions WHERE substr(date,1,7) = ? AND type = ?;";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, yearMonth);
            ps.setString(2, type);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.getDouble("total"); // returns 0.0 if null
            }
        }
    }
}