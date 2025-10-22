package com.example.expensetracker.ui;

import com.example.expensetracker.dao.TransactionDao;
import com.example.expensetracker.model.Transaction;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.List;

/**
 * Window showing all transactions in a JTable with Add/Edit/Delete actions.
 */
public class TransactionListWindow extends JDialog {

    private final TransactionTableModel tableModel = new TransactionTableModel();
    private final JTable table = new JTable(tableModel);

    public TransactionListWindow(Window owner) {
        super(owner, "Transactions", ModalityType.APPLICATION_MODAL);
        setSize(800, 400);
        setLocationRelativeTo(owner);
        initUI();
        loadData();
    }

    private void initUI() {
        JPanel panel = new JPanel(new BorderLayout(8,8));
        panel.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);

        JScrollPane scroll = new JScrollPane(table);
        panel.add(scroll, BorderLayout.CENTER);

        JPanel toolbar = new JPanel();
        JButton btnAdd = new JButton("Add");
        JButton btnEdit = new JButton("Edit");
        JButton btnDelete = new JButton("Delete");
        toolbar.add(btnAdd);
        toolbar.add(btnEdit);
        toolbar.add(btnDelete);

        panel.add(toolbar, BorderLayout.NORTH);

        add(panel);

        btnAdd.addActionListener(e -> {
            TransactionFormWindow form = new TransactionFormWindow(this, null);
            form.setVisible(true);
            loadData();
        });

        btnEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a transaction to edit.", "No selection", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            int modelRow = table.convertRowIndexToModel(row);
            Transaction t = tableModel.getTransactionAt(modelRow);
            TransactionFormWindow form = new TransactionFormWindow(this, t);
            form.setVisible(true);
            loadData();
        });

        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a transaction to delete.", "No selection", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            int modelRow = table.convertRowIndexToModel(row);
            Transaction t = tableModel.getTransactionAt(modelRow);
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Delete transaction ID " + t.getId() + "?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    TransactionDao.deleteTransaction(t.getId());
                    loadData();
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Failed to delete: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    private void loadData() {
        try {
            List<Transaction> list = TransactionDao.getAllTransactions();
            tableModel.setTransactions(list);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to load transactions: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static class TransactionTableModel extends AbstractTableModel {
        private List<Transaction> transactions = List.of();
        private final String[] cols = {"ID", "Date", "Type", "Category", "Amount", "Note"};

        public void setTransactions(List<Transaction> transactions) {
            this.transactions = transactions;
            fireTableDataChanged();
        }

        public Transaction getTransactionAt(int row) {
            return transactions.get(row);
        }

        @Override
        public int getRowCount() {
            return transactions.size();
        }

        @Override
        public int getColumnCount() {
            return cols.length;
        }

        @Override
        public String getColumnName(int column) {
            return cols[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Transaction t = transactions.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> t.getId();
                case 1 -> t.getDate();
                case 2 -> t.getType();
                case 3 -> t.getCategory();
                case 4 -> String.format("%.2f", t.getAmount());
                case 5 -> t.getNote();
                default -> "";
            };
        }
    }
}