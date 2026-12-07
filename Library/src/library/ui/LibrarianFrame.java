package library.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import library.exceptions.MaterialNotAvailableException;
import library.model.Book;
import library.model.EBook;
import library.model.Librarian;
import library.model.Loan;
import library.model.Magazine;
import library.model.Material;
import library.model.Person;
import library.model.User;
import library.services.AuthService;
import library.services.DataRepository;
import library.services.FineService;
import library.services.LibraryCatalog;
import library.services.LoanService;

/** Window for librarians: manage the catalog and view loan reports. */
public final class LibrarianFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private transient Librarian librarian;
    private transient AuthService authService;
    private transient LibraryCatalog catalog;
    private transient FineService fineService;
    private transient LoanService loanService;
    private transient DataRepository dataRepository;

    private JTextField searchField = new JTextField(15);
    private DefaultTableModel model = new DefaultTableModel(
            new String[] {"ID", "Type", "Title", "Year", "Details", "Status"}, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private JTable table = new JTable(this.model);

    public LibrarianFrame(Librarian librarian, AuthService authService, LibraryCatalog catalog,
                          FineService fineService, LoanService loanService, DataRepository dataRepository) {
        super("Library - Librarian");
        this.librarian = librarian;
        this.authService = authService;
        this.catalog = catalog;
        this.fineService = fineService;
        this.loanService = loanService;
        this.dataRepository = dataRepository;

        JPanel north = new JPanel(new FlowLayout());
        JButton searchButton = new JButton("Search");
        north.add(new JLabel("Librarian: " + librarian.getName() + " | Shift: " + librarian.getShift()));
        north.add(this.searchField);
        north.add(searchButton);
        add(north, BorderLayout.NORTH);
        add(new JScrollPane(this.table), BorderLayout.CENTER);

        JPanel south = new JPanel(new FlowLayout());
        JButton addButton = new JButton("Add Material");
        JButton deleteButton = new JButton("Delete Selected");
        JButton addUserButton = new JButton("Add User");
        JButton dueButton = new JButton("Due Soon (24h)");
        JButton loansButton = new JButton("All Loans");
        JButton logoutButton = new JButton("Logout");
        south.add(addButton);
        south.add(deleteButton);
        south.add(addUserButton);
        south.add(dueButton);
        south.add(loansButton);
        south.add(logoutButton);
        add(south, BorderLayout.SOUTH);

        searchButton.addActionListener(e -> refresh());
        addButton.addActionListener(e -> addMaterial());
        deleteButton.addActionListener(e -> deleteMaterial());
        addUserButton.addActionListener(e -> addUser());
        dueButton.addActionListener(e -> showLoans(this.loanService.getUpcomingDueReport(), "Due Soon (24h)"));
        loansButton.addActionListener(e -> showAllLoans());
        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame(this.authService, this.catalog, this.fineService, this.loanService, this.dataRepository);
        });

        refresh();
        setSize(1100, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Warning", JOptionPane.WARNING_MESSAGE);
    }

    private void refresh() {
        String query = this.searchField.getText().trim();
        if (query.contains(",")) {
            warn("The search cannot contain commas.");
            return;
        }
        this.model.setRowCount(0);
        for (Material m : this.catalog.searchMaterials(query)) {
            this.model.addRow(new Object[] {m.getId(), m.getType(), m.getTitle(), m.getPublicationYear(),
                    m.getDetails(), m.isAvailable() ? "Available" : "On loan"});
        }
    }

    private void addMaterial() {
        String[] types = {"Book", "EBook", "Magazine"};
        int choice = JOptionPane.showOptionDialog(this, "Choose the material type:", "Add Material",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, types, types[0]);
        if (choice == -1) {
            return;
        }
        String type = types[choice];
        String[] labels = {"ID", "Title", "Publisher", "Year"};
        if (type.equals("Book")) {
            labels = new String[] {"ID", "Title", "Publisher", "Year", "ISBN", "Author", "Pages", "Genre"};
        } else if (type.equals("EBook")) {
            labels = new String[] {"ID", "Title", "Publisher", "Year", "ISBN", "Author", "Pages", "Genre",
                "Size (MB)", "Format", "URL"};
        } else {
            labels = new String[] {"ID", "Title", "Publisher", "Year", "ISSN", "Edition", "Month"};
        }

        JPanel panel = new JPanel(new GridLayout(labels.length, 2));
        JTextField[] fields = new JTextField[labels.length];
        for (int i = 0; i < labels.length; i++) {
            fields[i] = new JTextField(15);
            panel.add(new JLabel(labels[i] + ":"));
            panel.add(fields[i]);
        }
        if (JOptionPane.showConfirmDialog(this, panel, "Add " + type, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }

        String[] v = new String[labels.length];
        for (int i = 0; i < labels.length; i++) {
            v[i] = fields[i].getText().trim();
            if (v[i].isEmpty() || v[i].contains(",")) {
                warn(labels[i] + " is required and cannot contain commas.");
                return;
            }
        }
        try {
            int year = Integer.parseInt(v[3]);
            Material material;
            if (type.equals("Book")) {
                material = new Book(v[0], v[1], v[2], year, v[4], v[5], Integer.parseInt(v[6]), v[7]);
            } else if (type.equals("EBook")) {
                material = new EBook(v[0], v[1], v[2], year, v[4], v[5], Integer.parseInt(v[6]), v[7],
                        Double.parseDouble(v[8]), v[9], v[10]);
            } else {
                material = new Magazine(v[0], v[1], v[2], year, v[4], Integer.parseInt(v[5]), v[6]);
            }
            this.catalog.registerMaterial(material);
            this.dataRepository.saveData(this.authService, this.catalog, this.loanService);
            refresh();
            JOptionPane.showMessageDialog(this, "Material added.");
        } catch (NumberFormatException e) {
            showError("Year, pages, edition and size must be valid numbers.");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void addUser() {
        JTextField idField = new JTextField(15);
        JTextField nameField = new JTextField(15);
        JTextField emailField = new JTextField(15);
        JPasswordField passwordField = new JPasswordField(15);
        JComboBox<String> roleBox = new JComboBox<>(new String[] {"User", "Librarian"});
        JTextField extraField = new JTextField(15);

        JPanel panel = new JPanel(new GridLayout(6, 2));
        panel.add(new JLabel("ID:"));
        panel.add(idField);
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Email:"));
        panel.add(emailField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        panel.add(new JLabel("Role:"));
        panel.add(roleBox);
        panel.add(new JLabel("Loan Limit / Shift:"));
        panel.add(extraField);

        if (JOptionPane.showConfirmDialog(this, panel, "Add User", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());
            String role = (String) roleBox.getSelectedItem();
            String extra = extraField.getText().trim();

            if (id.isEmpty() || name.isEmpty() || email.isEmpty() || password.isBlank() || extra.isEmpty()) {
                throw new IllegalArgumentException("All fields are required.");
            }
            // The password is only stored hashed, so commas in it cannot corrupt the CSV.
            if (id.contains(",") || name.contains(",") || email.contains(",") || extra.contains(",")) {
                throw new IllegalArgumentException("Fields cannot contain commas.");
            }
            if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
                throw new IllegalArgumentException("Email is not valid.");
            }

            String passwordHash = AuthService.hashPassword(password);
            Person person;
            if ("User".equals(role)) {
                int loanLimit = Integer.parseInt(extra);
                if (loanLimit <= 0) {
                    throw new IllegalArgumentException("Loan limit must be a positive number.");
                }
                person = new User(id, name, email, passwordHash, loanLimit);
            } else {
                person = new Librarian(id, name, email, passwordHash, extra);
            }
            this.authService.registerPerson(person);
            this.dataRepository.saveData(this.authService, this.catalog, this.loanService);
            JOptionPane.showMessageDialog(this, role + " " + name + " (" + id + ") added.");
        } catch (NumberFormatException e) {
            showError("Loan limit must be a valid whole number.");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void deleteMaterial() {
        int row = this.table.getSelectedRow();
        if (row == -1) {
            warn("Select a material first.");
            return;
        }
        String id = (String) this.model.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Delete material " + id + "?", "Delete Selected",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (this.catalog.deleteMaterial(id)) {
                this.dataRepository.saveData(this.authService, this.catalog, this.loanService);
                refresh();
            } else {
                showError("Material not found.");
            }
        } catch (MaterialNotAvailableException e) {
            showError(e.getMessage());
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void showAllLoans() {
        try {
            this.fineService.processFines(this.loanService.obtainAllLoans());
            showLoans(this.loanService.obtainAllLoans(), "All Loans");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void showLoans(List<Loan> loans, String title) {
        StringBuilder text = new StringBuilder();
        for (Loan l : loans) {
            text.append(l).append("\n");
        }
        if (loans.isEmpty()) {
            text.append("No loans to show.");
        }
        JTextArea area = new JTextArea(text.toString(), 15, 50);
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), title, JOptionPane.PLAIN_MESSAGE);
    }
}
