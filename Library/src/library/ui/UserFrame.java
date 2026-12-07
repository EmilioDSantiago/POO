package library.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import library.exceptions.LoanLimitExceededException;
import library.exceptions.MaterialNotAvailableException;
import library.exceptions.PendingDebtException;
import library.model.Loan;
import library.model.Material;
import library.model.User;
import library.services.AuthService;
import library.services.DataRepository;
import library.services.FineService;
import library.services.LibraryCatalog;
import library.services.LoanService;

/** Window for library users: browse, borrow, return and pay debt. */
public final class UserFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private transient User user;
    private transient AuthService authService;
    private transient LibraryCatalog catalog;
    private transient FineService fineService;
    private transient LoanService loanService;
    private transient DataRepository dataRepository;

    private JLabel statusLabel = new JLabel();
    private JTextField searchField = new JTextField(15);
    private JCheckBox availableBox = new JCheckBox("Available only");
    private DefaultTableModel model = new DefaultTableModel(
            new String[] {"ID", "Type", "Title", "Year", "Details", "Status"}, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private JTable table = new JTable(this.model);

    public UserFrame(User user, AuthService authService, LibraryCatalog catalog, FineService fineService,
                     LoanService loanService, DataRepository dataRepository) {
        super("Library - User");
        this.user = user;
        this.authService = authService;
        this.catalog = catalog;
        this.fineService = fineService;
        this.loanService = loanService;
        this.dataRepository = dataRepository;

        JPanel north = new JPanel(new FlowLayout());
        JButton searchButton = new JButton("Search");
        north.add(this.statusLabel);
        north.add(this.searchField);
        north.add(this.availableBox);
        north.add(searchButton);
        add(north, BorderLayout.NORTH);
        add(new JScrollPane(this.table), BorderLayout.CENTER);

        JPanel south = new JPanel(new FlowLayout());
        JButton borrowButton = new JButton("Borrow Selected");
        JButton returnButton = new JButton("Return Loan");
        JButton historyButton = new JButton("My History");
        JButton payButton = new JButton("Pay Debt");
        JButton logoutButton = new JButton("Logout");
        south.add(borrowButton);
        south.add(returnButton);
        south.add(historyButton);
        south.add(payButton);
        south.add(logoutButton);
        add(south, BorderLayout.SOUTH);

        searchButton.addActionListener(e -> refresh());
        borrowButton.addActionListener(e -> borrow());
        returnButton.addActionListener(e -> returnLoan());
        historyButton.addActionListener(e -> showHistory());
        payButton.addActionListener(e -> payDebt());
        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame(this.authService, this.catalog, this.fineService, this.loanService, this.dataRepository);
        });

        refresh();
        setSize(800, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void refresh() {
        String query = this.searchField.getText().trim();
        if (query.contains(",")) {
            JOptionPane.showMessageDialog(this, "The search cannot contain commas.", "Warning",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        this.statusLabel.setText("User: " + this.user.getName() + " | Loans: " + this.user.getActiveLoans() + "/"
                + this.user.getLoanLimit() + " | Fine: $" + this.user.getAccumulatedFine());
        this.model.setRowCount(0);
        for (Material m : this.catalog.searchMaterials(query)) {
            if (this.availableBox.isSelected() && !m.isAvailable()) {
                continue;
            }
            this.model.addRow(new Object[] {m.getId(), m.getType(), m.getTitle(), m.getPublicationYear(),
                    m.getDetails(), m.isAvailable() ? "Available" : "On loan"});
        }
    }

    private void borrow() {
        int row = this.table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a material first.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Material material = this.catalog.searchById((String) this.model.getValueAt(row, 0));
            Loan loan = this.loanService.processLoan(this.user, material);
            this.dataRepository.saveData(this.authService, this.catalog, this.loanService);
            refresh();
            JOptionPane.showMessageDialog(this, "Loan created. Due date: " + loan.getDueDate());
        } catch (PendingDebtException | LoanLimitExceededException | MaterialNotAvailableException e) {
            showError(e.getMessage());
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void returnLoan() {
        try {
            List<Loan> loans = this.loanService.getActiveLoansByUser(this.user);
            if (loans.isEmpty()) {
                JOptionPane.showMessageDialog(this, "You have no active loans.");
                return;
            }
            Object selected = JOptionPane.showInputDialog(this, "Choose the loan to return:", "Return Loan",
                    JOptionPane.QUESTION_MESSAGE, null, loans.toArray(), loans.get(0));
            if (selected == null) {
                return;
            }
            BigDecimal fine = this.loanService.processReturn((Loan) selected);
            this.dataRepository.saveData(this.authService, this.catalog, this.loanService);
            refresh();
            String message = "Loan returned.";
            if (fine.signum() > 0) {
                message += " Fine applied: $" + fine;
            }
            JOptionPane.showMessageDialog(this, message);
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void showHistory() {
        try {
            StringBuilder text = new StringBuilder("ACTIVE LOANS\n");
            for (Loan l : this.loanService.getActiveLoansByUser(this.user)) {
                text.append(l).append("\n");
            }
            text.append("\nRETURNED LOANS\n");
            for (Loan l : this.loanService.getReturnedHistoryByUser(this.user)) {
                text.append(l).append("\n");
            }
            JTextArea area = new JTextArea(text.toString(), 15, 50);
            area.setEditable(false);
            JOptionPane.showMessageDialog(this, new JScrollPane(area), "My History", JOptionPane.PLAIN_MESSAGE);
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void payDebt() {
        try {
            if (!this.user.hasDebt()) {
                JOptionPane.showMessageDialog(this, "You have no debt to pay.");
                return;
            }
            this.fineService.payDebt(this.user);
            this.dataRepository.saveData(this.authService, this.catalog, this.loanService);
            refresh();
            JOptionPane.showMessageDialog(this, "Debt paid.");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }
}
