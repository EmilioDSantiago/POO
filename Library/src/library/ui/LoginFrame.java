package library.ui;

import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import library.model.Librarian;
import library.model.Person;
import library.model.User;
import library.services.AuthService;
import library.services.DataRepository;
import library.services.FineService;
import library.services.LibraryCatalog;
import library.services.LoanService;

/** Simple login window. */
public final class LoginFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private transient AuthService authService;
    private transient LibraryCatalog catalog;
    private transient FineService fineService;
    private transient LoanService loanService;
    private transient DataRepository dataRepository;

    private JTextField idField = new JTextField();
    private JPasswordField passwordField = new JPasswordField();

    public LoginFrame(AuthService authService, LibraryCatalog catalog, FineService fineService,
                      LoanService loanService, DataRepository dataRepository) {
        super("Library - Login");
        this.authService = authService;
        this.catalog = catalog;
        this.fineService = fineService;
        this.loanService = loanService;
        this.dataRepository = dataRepository;

        setLayout(new GridLayout(3, 2));
        add(new JLabel("User ID:"));
        add(this.idField);
        add(new JLabel("Password:"));
        add(this.passwordField);
        add(new JLabel(""));
        JButton loginButton = new JButton("Login");
        add(loginButton);
        loginButton.addActionListener(e -> login());

        setSize(350, 180);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    private void login() {
        String id = this.idField.getText().trim();
        String password = new String(this.passwordField.getPassword()).trim();
        if (id.isEmpty() || password.isEmpty() || id.contains(",") || password.contains(",")) {
            JOptionPane.showMessageDialog(this, "ID and password are required and cannot contain commas.",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Person person = this.authService.authenticateUser(id, password);
            if (person == null) {
                JOptionPane.showMessageDialog(this, "Invalid ID or password.", "Error", JOptionPane.ERROR_MESSAGE);
            } else if (person instanceof User) {
                dispose();
                new UserFrame((User) person, this.authService, this.catalog, this.fineService,
                        this.loanService, this.dataRepository);
            } else if (person instanceof Librarian) {
                dispose();
                new LibrarianFrame((Librarian) person, this.authService, this.catalog, this.fineService,
                        this.loanService, this.dataRepository);
            }
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
