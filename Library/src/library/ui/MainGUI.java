package library.ui;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import library.services.AuthService;
import library.services.DataRepository;
import library.services.FineService;
import library.services.LibraryCatalog;
import library.services.LoanService;

/** Entry point of the Swing application. */
public class MainGUI {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> { // invokeLater ensures that the GUI is created on the Event Dispatch Thread 
            AuthService authService = new AuthService();
            LibraryCatalog catalog = new LibraryCatalog();
            FineService fineService = new FineService();
            LoanService loanService = new LoanService(fineService);
            DataRepository dataRepository = new DataRepository();

            try {
                if (!dataRepository.loadData(authService, catalog, loanService)) {
                    dataRepository.loadDemoData(authService, catalog, loanService);
                    dataRepository.saveData(authService, catalog, loanService);
                }
                fineService.processFines(loanService.obtainAllLoans());
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            new LoginFrame(authService, catalog, fineService, loanService, dataRepository);
        });
    }
}
