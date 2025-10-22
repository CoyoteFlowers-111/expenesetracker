package com.example.expensetracker.ui;

import com.example.expensetracker.dao.TransactionDao;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Main dashboard window showing total expenses/income for current month and quick actions.
 */
public class MainDashboard extends JFrame {

    private final JLabel lblExpenses = new JLabel("Expenses: $0.00");
    private final JLabel lblIncome = new JLabel("Income: $0.00");
    private final JButton btnAdd = new JButton("Add Transaction");
    private final JButton btnView = new JButton("View Transactions");

    public MainDashboard() {
        setTitle("ExpenseTracker - Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 200);
        setLocationRelativeTo(null);

        initUI();
        refreshTotals();
    }

    private void initUI() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        JPanel top = new JPanel(new GridLayout(2,1));
        lblExpenses.setFont(lblExpenses.getFont().deriveFont(Font.BOLD, 16f));
        lblIncome.setFont(lblIncome.getFont().deriveFont(Font.BOLD, 16f));
        top.add(lblIncome);
        top.add(lblExpenses);

        JPanel buttons = new JPanel();
        buttons.add(btnAdd);
        buttons.add(btnView);

        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panel.add(top, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);

        add(panel);

        btnAdd.addActionListener(e -> {
            TransactionFormWindow form = new TransactionFormWindow(this, null);
            form.setVisible(true);
            // After possible save, refresh totals
            refreshTotals();
        });

        btnView.addActionListener(e -> {
            TransactionListWindow listWindow = new TransactionListWindow(this);
            listWindow.setVisible(true);
            refreshTotals();
        });
    }

    /**
     * Compute totals for current month and display.
     */
    private void refreshTotals() {
        try {
            LocalDate now = LocalDate.now();
            String ym = now.format(DateTimeFormatter.ofPattern("yyyy-MM"));
            double income = TransactionDao.sumAmountForMonth(ym, "Income");
            double expenses = TransactionDao.sumAmountForMonth(ym, "Expense");
            lblIncome.setText(String.format("Income: $%.2f", income));
            lblExpenses.setText(String.format("Expenses: $%.2f", expenses));
        } catch (Exception ex) {
            ex.printStackTrace();
            lblIncome.setText("Income: $0.00");
            lblExpenses.setText("Expenses: $0.00");
        }
    }
}