package com.example.expensetracker.ui;

import com.example.expensetracker.dao.TransactionDao;
import com.example.expensetracker.model.Transaction;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Dialog to add/edit a Transaction.
 */
public class TransactionFormWindow extends JDialog {

    private final JComboBox<String> cbType = new JComboBox<>(new String[]{"Expense", "Income"});
    private final JTextField tfAmount = new JTextField(12);
    private final JTextField tfDate = new JTextField(10); // yyyy-MM-dd
    private final JComboBox<String> cbCategory = new JComboBox<>(new String[]{"Food", "Transport", "Bills", "Entertainment", "Others"});
    private final JTextArea taNote = new JTextArea(4, 20);

    private final JButton btnSave = new JButton("Save");
    private final JButton btnCancel = new JButton("Cancel");

    private final Transaction editing; // null => adding

    public TransactionFormWindow(Window owner, Transaction editing) {
        super(owner, (editing == null ? "Add Transaction" : "Edit Transaction"), ModalityType.APPLICATION_MODAL);
        this.editing = editing;
        setSize(420, 320);
        setLocationRelativeTo(owner);
        initUI();
        if (editing != null) {
            populate(editing);
        } else {
            tfDate.setText(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE));
        }
    }

    private void initUI() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6,6,6,6);
        gbc.anchor = GridBagConstraints.WEST;

        int y = 0;

        gbc.gridx = 0; gbc.gridy = y;
        form.add(new JLabel("Type:"), gbc);
        gbc.gridx = 1;
        form.add(cbType, gbc);

        y++;
        gbc.gridx = 0; gbc.gridy = y;
        form.add(new JLabel("Amount:"), gbc);
        gbc.gridx = 1;
        form.add(tfAmount, gbc);

        y++;
        gbc.gridx = 0; gbc.gridy = y;
        form.add(new JLabel("Date (yyyy-MM-dd):"), gbc);
        gbc.gridx = 1;
        form.add(tfDate, gbc);

        y++;
        gbc.gridx = 0; gbc.gridy = y;
        form.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1;
        form.add(cbCategory, gbc);

        y++;
        gbc.gridx = 0; gbc.gridy = y;
        gbc.gridwidth = 2;
        form.add(new JLabel("Note:"), gbc);

        y++;
        gbc.gridx = 0; gbc.gridy = y;
        gbc.gridwidth = 2;
        JScrollPane sp = new JScrollPane(taNote);
        form.add(sp, gbc);

        JPanel buttons = new JPanel();
        buttons.add(btnSave);
        buttons.add(btnCancel);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(form, BorderLayout.CENTER);
        getContentPane().add(buttons, BorderLayout.SOUTH);

        btnCancel.addActionListener(e -> dispose());

        btnSave.addActionListener(e -> {
            try {
                Transaction t = (editing == null) ? new Transaction() : editing;

                String type = (String) cbType.getSelectedItem();
                String amountStr = tfAmount.getText().trim();
                double amount = Double.parseDouble(amountStr);
                if (amount < 0) throw new NumberFormatException("Amount must be non-negative");

                String dateStr = tfDate.getText().trim();
                // Validate date format
                LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE);

                String category = (String) cbCategory.getSelectedItem();
                String note = taNote.getText();

                t.setType(type);
                t.setAmount(amount);
                t.setDate(dateStr);
                t.setCategory(category);
                t.setNote(note);

                if (editing == null) {
                    TransactionDao.insertTransaction(t);
                } else {
                    TransactionDao.updateTransaction(t);
                }

                dispose();
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Invalid amount: " + nfe.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Failed to save transaction: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private void populate(Transaction t) {
        cbType.setSelectedItem(t.getType());
        tfAmount.setText(String.format("%.2f", t.getAmount()));
        tfDate.setText(t.getDate());
        if (t.getCategory() != null) cbCategory.setSelectedItem(t.getCategory());
        taNote.setText(t.getNote());
    }
}