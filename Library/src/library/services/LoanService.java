package library.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import library.exceptions.LoanLimitExceededException;
import library.exceptions.MaterialNotAvailableException;
import library.exceptions.PendingDebtException;
import library.model.Loan;
import library.model.LoanStatus;
import library.model.Material;
import library.model.User;

/** Applies the borrowing rules and keeps users, materials and loans synchronized. */
public class LoanService {

    public static final int DEFAULT_LOAN_DAYS = 14;

    private Repository<Loan> loanRepo = new Repository<>();
    private FineService fineService;

    public LoanService(FineService fineService) {
        if (fineService == null) {
            throw new IllegalArgumentException("fineService cannot be null");
        }
        this.fineService = fineService;
    }

    public Loan processLoan(User user, Material material)
            throws PendingDebtException, LoanLimitExceededException, MaterialNotAvailableException {
        if (user == null || material == null) {
            throw new IllegalArgumentException("user and material cannot be null");
        }
        if (user.hasDebt()) {
            throw new PendingDebtException("User " + user.getId() + " has a pending debt of " + user.getAccumulatedFine());
        }
        if (!user.canBorrow()) {
            throw new LoanLimitExceededException("User " + user.getId() + " reached the limit of " + user.getLoanLimit() + " active loans");
        }
        if (!material.isAvailable()) {
            throw new MaterialNotAvailableException("Material " + material.getId() + " is not available");
        }
        String id;
        do {
            id = "LN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (this.loanRepo.searchById(id) != null);
        Loan loan = new Loan(id, user, material, LocalDate.now(), LocalDate.now().plusDays(DEFAULT_LOAN_DAYS));
        material.setAvailable(false);
        user.incrementLoan();
        this.loanRepo.addElement(id, loan);
        return loan;
    }

    public void addExistingLoan(Loan loan) {
        if (loan == null) {
            throw new IllegalArgumentException("Loan cannot be null");
        }
        if (!this.loanRepo.addElement(loan.getId(), loan)) {
            throw new IllegalArgumentException("A loan with ID " + loan.getId() + " already exists");
        }
    }

    public BigDecimal processReturn(Loan loan) {
        if (loan == null) {
            throw new IllegalArgumentException("Loan cannot be null");
        }
        if (loan.getStatus() == LoanStatus.RETURNED) {
            throw new IllegalArgumentException("Loan " + loan.getId() + " is already returned");
        }
        BigDecimal fine = this.fineService.applyReturnFine(loan, LocalDate.now());
        loan.registerReturn(LocalDate.now());
        return fine;
    }

    public List<Loan> getUpcomingDueReport() {
        return this.refreshStatuses().stream()
                .filter(l -> l.getStatus() == LoanStatus.ACTIVE
                        && l.calculateDaysRemaining() >= 0 && l.calculateDaysRemaining() <= 1)
                .sorted((a, b) -> a.getDueDate().compareTo(b.getDueDate()))
                .collect(Collectors.toList());
    }

    public List<Loan> getActiveLoansByUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        return this.refreshStatuses().stream()
                .filter(l -> l.getUser().equals(user)
                        && (l.getStatus() == LoanStatus.ACTIVE || l.getStatus() == LoanStatus.OVERDUE))
                .collect(Collectors.toList());
    }

    public List<Loan> getReturnedHistoryByUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        return this.loanRepo.obtainAll().stream()
                .filter(l -> l.getUser().equals(user) && l.getStatus() == LoanStatus.RETURNED)
                .collect(Collectors.toList());
    }

    public Loan searchById(String id) {
        return this.loanRepo.searchById(id);
    }

    public List<Loan> obtainAllLoans() {
        return this.loanRepo.obtainAll();
    }

    /** Marks late ACTIVE loans as OVERDUE and returns a fresh list of all loans. */
    private List<Loan> refreshStatuses() {
        List<Loan> loans = this.obtainAllLoans();
        this.fineService.processFines(loans);
        return loans;
    }
}
