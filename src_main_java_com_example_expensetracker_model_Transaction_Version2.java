package com.example.expensetracker.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Model class representing a Transaction.
 *
 * Fields:
 * - id: primary key (0 means not persisted yet)
 * - type: "Expense" or "Income"
 * - amount: positive real number
 * - date: ISO 8601 string "yyyy-MM-dd"
 * - category: category name
 * - note: optional note
 */
public class Transaction {
    private int id;
    private String type;
    private double amount;
    private String date; // stored as yyyy-MM-dd
    private String category;
    private String note;

    public static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE;

    // No-arg constructor
    public Transaction() {
    }

    // Constructor without id (for creating new ones)
    public Transaction(String type, double amount, String date, String category, String note) {
        this(0, type, amount, date, category, note);
    }

    // Full constructor
    public Transaction(int id, String type, double amount, String date, String category, String note) {
        this.id = id;
        this.type = type;
        this.amount = amount;
        this.date = date;
        this.category = category;
        this.note = note;
    }

    public int getId() {
        return id;
    }

    // setId typically used after inserting (from generated key)
    public void setId(int id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    /**
     * Set transaction type. Expected "Expense" or "Income".
     */
    public void setType(String type) {
        this.type = type;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    /**
     * Date in ISO format (yyyy-MM-dd)
     */
    public String getDate() {
        return date;
    }

    /**
     * Set date as ISO string (yyyy-MM-dd). For convenience you can use:
     *     transaction.setDate(LocalDate.now().format(Transaction.ISO));
     */
    public void setDate(String date) {
        this.date = date;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    // Helper to get LocalDate
    public LocalDate getLocalDate() {
        return LocalDate.parse(date, ISO);
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "id=" + id +
                ", type='" + type + '\'' +
                ", amount=" + amount +
                ", date='" + date + '\'' +
                ", category='" + category + '\'' +
                ", note='" + note + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Transaction that = (Transaction) o;
        return id == that.id &&
                Double.compare(that.amount, amount) == 0 &&
                Objects.equals(type, that.type) &&
                Objects.equals(date, that.date) &&
                Objects.equals(category, that.category) &&
                Objects.equals(note, that.note);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, type, amount, date, category, note);
    }
}