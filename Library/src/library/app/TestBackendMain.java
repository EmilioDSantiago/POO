package library.app;

import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import library.exceptions.LoanLimitExceededException;
import library.exceptions.MaterialNotAvailableException;
import library.exceptions.PendingDebtException;
import library.model.Book;
import library.model.EBook;
import library.model.Loan;
import library.model.LoanStatus;
import library.model.Magazine;
import library.model.Material;
import library.model.Person;
import library.model.User;
import library.services.AuthService;
import library.services.DataRepository;
import library.services.FineService;
import library.services.LibraryCatalog;
import library.services.LoanService;
import library.services.Repository;

/** Automated console verification suite for the backend (no JUnit). */
public class TestBackendMain {

    private static int passed = 0, failed = 0;

    private static AuthService auth;
    private static LibraryCatalog catalog;
    private static FineService fineService;
    private static LoanService loanService;
    private static DataRepository data = new DataRepository();

    public static void main(String[] args) {
        try {
            testInputValidation();
            testAuthentication();
            testCatalogOperations();
            testLoanRulesAndExceptions();
            testOverdueReturnFine();
            testUpcomingDueReport();
            testCsvRoundTrip();
            resetFixture();
            data.saveData(auth, catalog, loanService);
            System.out.println("Clean demo data saved to the data/ folder.");
        } catch (Exception e) {
            check("Unexpected exception: " + e, false);
        }
        System.out.println("\nTotal: " + (passed + failed) + " | Passed: " + passed + " | Failed: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void check(String name, boolean condition) {
        System.out.println((condition ? "[PASS] " : "[FAIL] ") + name);
        if (condition) {
            passed++;
        } else {
            failed++;
        }
    }

    private static void expectIllegalArgument(String name, Runnable action) {
        try {
            action.run();
            check(name, false);
        } catch (IllegalArgumentException e) {
            check(name, true);
        }
    }

    private static void resetFixture() {
        auth = new AuthService();
        catalog = new LibraryCatalog();
        fineService = new FineService();
        loanService = new LoanService(fineService);
        data.loadDemoData(auth, catalog, loanService);
    }

    private static User user(String id) {
        return (User) auth.searchById(id);
    }

    // 1. Input validation
    private static void testInputValidation() {
        System.out.println("=== 1. Input validation ===");
        int nextYear = LocalDate.now().getYear() + 1;
        expectIllegalArgument("User rejects null id", () -> new User(null, "Ann", "a@b.com", "h", 3));
        expectIllegalArgument("User rejects blank name", () -> new User("U9", "  ", "a@b.com", "h", 3));
        expectIllegalArgument("User rejects comma in name", () -> new User("U9", "Doe, John", "a@b.com", "h", 3));
        expectIllegalArgument("User rejects line break in id", () -> new User("U\n9", "Ann", "a@b.com", "h", 3));
        expectIllegalArgument("User rejects email without '@'", () -> new User("U9", "Ann", "ab.com", "h", 3));
        expectIllegalArgument("User rejects email without '.'", () -> new User("U9", "Ann", "a@bcom", "h", 3));
        expectIllegalArgument("User rejects loanLimit < 1", () -> new User("U9", "Ann", "a@b.com", "h", 0));
        expectIllegalArgument("User rejects negative activeLoans",
                () -> new User("U9", "Ann", "a@b.com", "h", 3, -1, new BigDecimal("0.00")));
        expectIllegalArgument("User rejects negative fine",
                () -> new User("U9", "Ann", "a@b.com", "h", 3, 0, new BigDecimal("-1.00")));
        expectIllegalArgument("User rejects null fine",
                () -> new User("U9", "Ann", "a@b.com", "h", 3, 0, null));
        expectIllegalArgument("addFine rejects null", () -> new User("U9", "Ann", "a@b.com", "h", 3).addFine(null));
        expectIllegalArgument("addFine rejects zero",
                () -> new User("U9", "Ann", "a@b.com", "h", 3).addFine(BigDecimal.ZERO));
        expectIllegalArgument("Book rejects pageCount <= 0",
                () -> new Book("B9", "T", "P", 2000, "111", "Au", 0, "G"));
        expectIllegalArgument("Book rejects year < 1450",
                () -> new Book("B9", "T", "P", 1449, "111", "Au", 10, "G"));
        expectIllegalArgument("Book rejects year > next year",
                () -> new Book("B9", "T", "P", nextYear + 1, "111", "Au", 10, "G"));
        expectIllegalArgument("Book rejects comma in title",
                () -> new Book("B9", "A,B", "P", 2000, "111", "Au", 10, "G"));
        expectIllegalArgument("EBook rejects sizeMB <= 0",
                () -> new EBook("E9", "T", "P", 2000, "111", "Au", 10, "G", 0, "PDF", "a.com/x"));
        expectIllegalArgument("EBook rejects url without '.'",
                () -> new EBook("E9", "T", "P", 2000, "111", "Au", 10, "G", 1.5, "PDF", "localhost"));
        expectIllegalArgument("Magazine rejects edition <= 0",
                () -> new Magazine("G9", "T", "P", 2000, "1234-5678", 0, "May"));
        expectIllegalArgument("Loan rejects null user",
                () -> new Loan("L9", null, new Magazine("G9", "T", "P", 2000, "1", 1, "May"),
                        LocalDate.now(), LocalDate.now().plusDays(1)));
        expectIllegalArgument("Loan rejects dueDate before startDate", () -> {
            User u = new User("U9", "Ann", "a@b.com", "h", 3);
            new Loan("L9", u, new Magazine("G9", "T", "P", 2000, "1", 1, "May"),
                    LocalDate.now(), LocalDate.now().minusDays(1));
        });
        expectIllegalArgument("Loan.registerReturn rejects null date", () -> {
            User u = new User("U9", "Ann", "a@b.com", "h", 3);
            new Loan("L9", u, new Magazine("G9", "T", "P", 2000, "1", 1, "May"),
                    LocalDate.now(), LocalDate.now().plusDays(1)).registerReturn(null);
        });
        expectIllegalArgument("Repository rejects blank id", () -> new Repository<String>().addElement(" ", "x"));
        expectIllegalArgument("Repository rejects null element", () -> new Repository<String>().addElement("k", null));
        expectIllegalArgument("hashPassword rejects blank", () -> AuthService.hashPassword("  "));
        expectIllegalArgument("calculateFine rejects null loan",
                () -> new FineService().calculateFine(null, LocalDate.now()));
        expectIllegalArgument("registerPerson rejects null", () -> new AuthService().registerPerson(null));
        expectIllegalArgument("registerMaterial rejects null", () -> new LibraryCatalog().registerMaterial(null));
    }

    // 2. SHA-256 authentication
    private static void testAuthentication() {
        System.out.println("=== 2. SHA-256 authentication ===");
        resetFixture();
        check("SHA-256 of 'abc' is correct", AuthService.hashPassword("abc")
                .equals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"));
        Person ok = auth.authenticateUser("U001", "1234");
        check("Valid login returns the user", ok != null && ok.getId().equals("U001"));
        check("Valid librarian login", auth.authenticateUser("B001", "admin123") != null);
        check("Wrong password returns null", auth.authenticateUser("U001", "wrong") == null);
        check("Unknown ID returns null", auth.authenticateUser("U999", "1234") == null);
        expectIllegalArgument("Duplicate person ID is rejected",
                () -> auth.registerPerson(new User("U001", "Dup", "d@b.com", "h", 3)));
        check("obtainAllUsers returns 3 people", auth.obtainAllUsers().size() == 3);
    }

    // 3. Catalog operations
    private static void testCatalogOperations() throws MaterialNotAvailableException {
        System.out.println("=== 3. Catalog operations ===");
        resetFixture();
        check("Demo catalog has 5 materials", catalog.obtainAllMaterials().size() == 5);
        catalog.registerMaterial(new Book("M006", "Algorithms Unlocked", "MIT Press", 2013,
                "9780262518802", "Thomas H. Cormen", 237, "Computer Science"));
        check("Register new material", catalog.searchById("M006") != null && catalog.obtainAllMaterials().size() == 6);
        expectIllegalArgument("Duplicate material ID is rejected", () -> catalog.registerMaterial(
                new Book("M006", "Other", "P", 2000, "1", "A", 1, "G")));
        List<Material> byTitle = catalog.searchMaterials("CLEAN");
        check("Search by title is case-insensitive", byTitle.size() == 1 && byTitle.get(0).getId().equals("M001"));
        check("Search by ID", catalog.searchMaterials("m003").size() == 1);
        check("Search by type 'ebook' finds 2", catalog.searchMaterials("ebook").size() == 2);
        List<Material> all = catalog.searchMaterials(null);
        boolean sorted = true;
        for (int i = 1; i < all.size(); i++) {
            sorted = sorted && all.get(i - 1).getTitle().compareToIgnoreCase(all.get(i).getTitle()) <= 0;
        }
        check("Blank query returns all, sorted by title", all.size() == 6 && sorted);
        check("filterByAvailability(false) finds 2 loaned materials", catalog.filterByAvailability(false).size() == 2);
        check("filterByAvailability(true) finds 4 available materials", catalog.filterByAvailability(true).size() == 4);
        List<Material> copy = catalog.obtainAllMaterials();
        copy.clear();
        check("obtainAllMaterials returns a fresh copy", catalog.obtainAllMaterials().size() == 6);
        boolean blocked = false;
        try {
            catalog.deleteMaterial("M001");
        } catch (MaterialNotAvailableException e) {
            blocked = true;
        }
        check("Deleting a loaned material throws MaterialNotAvailableException", blocked && catalog.searchById("M001") != null);
        check("Deleting an available material returns true", catalog.deleteMaterial("M005") && catalog.searchById("M005") == null);
        check("Deleting an unknown material returns false", !catalog.deleteMaterial("M005"));
    }

    // 4. Loan rules and the 3 checked exceptions
    private static void testLoanRulesAndExceptions() throws Exception {
        System.out.println("=== 4. Loan rules & checked exceptions ===");
        resetFixture();
        User alex = user("U001");
        Material m3 = catalog.searchById("M003");
        Loan loan = loanService.processLoan(alex, m3);
        check("processLoan creates ACTIVE loan with 'LN-' id",
                loan.getStatus() == LoanStatus.ACTIVE && loan.getId().startsWith("LN-") && loan.getId().length() == 11);
        check("Loan is due in DEFAULT_LOAN_DAYS (14) days",
                loan.getDueDate().equals(LocalDate.now().plusDays(LoanService.DEFAULT_LOAN_DAYS)));
        check("Material unavailable and activeLoans synchronized", !m3.isAvailable() && alex.getActiveLoans() == 1);

        boolean thrown = false;
        try {
            loanService.processLoan(alex, m3);
        } catch (MaterialNotAvailableException e) {
            thrown = true;
        }
        check("MaterialNotAvailableException for an unavailable material", thrown && alex.getActiveLoans() == 1);

        loanService.processLoan(alex, catalog.searchById("M004"));
        loanService.processLoan(alex, catalog.searchById("M005"));
        catalog.registerMaterial(new Book("M006", "Algorithms Unlocked", "MIT Press", 2013,
                "9780262518802", "Thomas H. Cormen", 237, "Computer Science"));
        thrown = false;
        try {
            loanService.processLoan(alex, catalog.searchById("M006"));
        } catch (LoanLimitExceededException e) {
            thrown = true;
        }
        check("LoanLimitExceededException at the limit of 3", thrown && alex.getActiveLoans() == 3);

        thrown = false;
        try {
            loanService.processLoan(alex, catalog.searchById("M001"));
        } catch (LoanLimitExceededException e) {
            thrown = true;
        } catch (MaterialNotAvailableException e) {
            thrown = false;
        }
        check("Limit is checked before availability", thrown);

        User debtor = new User("U900", "Debt Dan", "dan@student.edu", AuthService.hashPassword("1234"), 3);
        debtor.addFine(new BigDecimal("10"));
        thrown = false;
        try {
            loanService.processLoan(debtor, catalog.searchById("M006"));
        } catch (PendingDebtException e) {
            thrown = true;
        }
        check("PendingDebtException for a user with debt", thrown && catalog.searchById("M006").isAvailable());
        check("Active loans of Alex = 3", loanService.getActiveLoansByUser(alex).size() == 3);
        expectIllegalArgument("processLoan rejects null user", () -> {
            try {
                loanService.processLoan(null, catalog.searchById("M006"));
            } catch (PendingDebtException | LoanLimitExceededException | MaterialNotAvailableException e) {
                throw new IllegalStateException(e);
            }
        });
    }

    // 5. Overdue fine and payDebt
    private static void testOverdueReturnFine() throws Exception {
        System.out.println("=== 5. Overdue return fine ===");
        resetFixture();
        User maya = user("U002");
        Loan overdue = loanService.searchById("LN-DEMO01");
        check("Demo loan is 5 days overdue", overdue.calculateOverdueDays(LocalDate.now()) == 5);
        check("Demo state: Maya has 2 active loans and 2 unavailable materials", maya.getActiveLoans() == 2
                && !overdue.getMaterial().isAvailable() && !loanService.searchById("LN-DEMO02").getMaterial().isAvailable());
        check("calculateFine = 50.00 for 5 days",
                fineService.calculateFine(overdue, LocalDate.now()).equals(new BigDecimal("50.00")));
        BigDecimal fine = loanService.processReturn(overdue);
        check("processReturn returns fine 50.00 (scale 2)", fine.equals(new BigDecimal("50.00")));
        check("User fine is 50.00 and has debt", maya.getAccumulatedFine().equals(new BigDecimal("50.00")) && maya.hasDebt());
        check("Loan RETURNED, material available, activeLoans decremented", overdue.getStatus() == LoanStatus.RETURNED
                && overdue.getReturnDate().equals(LocalDate.now())
                && overdue.getMaterial().isAvailable() && maya.getActiveLoans() == 1);
        expectIllegalArgument("Returning twice is rejected", () -> loanService.processReturn(overdue));
        check("Maya cannot borrow while in debt", !maya.canBorrow());
        boolean thrown = false;
        try {
            loanService.processLoan(maya, catalog.searchById("M003"));
        } catch (PendingDebtException e) {
            thrown = true;
        }
        check("Debt blocks a new loan", thrown);
        check("Returned history of Maya has 1 loan", loanService.getReturnedHistoryByUser(maya).size() == 1);
        fineService.payDebt(maya);
        check("payDebt clears the fine to 0.00", maya.getAccumulatedFine().equals(new BigDecimal("0.00")) && !maya.hasDebt());
        check("Maya can borrow again after paying", maya.canBorrow());
        Loan onTime = loanService.processLoan(user("U001"), catalog.searchById("M003"));
        check("On-time return has fine 0.00", loanService.processReturn(onTime).equals(new BigDecimal("0.00"))
                && !user("U001").hasDebt());
    }

    // 6. 24-hour upcoming due report
    private static void testUpcomingDueReport() {
        System.out.println("=== 6. Upcoming due report ===");
        resetFixture();
        List<Loan> report = loanService.getUpcomingDueReport();
        check("Report contains only the loan due tomorrow",
                report.size() == 1 && report.get(0).getId().equals("LN-DEMO02"));
        check("Reported loan has 1 day remaining", report.get(0).calculateDaysRemaining() == 1);
        check("Overdue loan has status OVERDUE and is not in the report",
                loanService.searchById("LN-DEMO01").getStatus() == LoanStatus.OVERDUE);
        check("processFines finds exactly 1 overdue loan",
                fineService.processFines(loanService.obtainAllLoans()).size() == 1);
        check("Maya has 2 active/overdue loans", loanService.getActiveLoansByUser(user("U002")).size() == 2);
        report.clear();
        check("Report is a fresh copy", loanService.getUpcomingDueReport().size() == 1);
    }

    // 7. Full CSV round-trip
    private static void testCsvRoundTrip() throws Exception {
        System.out.println("=== 7. CSV round-trip ===");
        resetFixture();
        User alex = user("U001");
        Loan returned = loanService.processLoan(alex, catalog.searchById("M003"));
        loanService.processReturn(returned);
        loanService.processLoan(alex, catalog.searchById("M004"));
        loanService.processReturn(loanService.searchById("LN-DEMO01"));
        data.saveData(auth, catalog, loanService);

        AuthService auth2 = new AuthService();
        LibraryCatalog catalog2 = new LibraryCatalog();
        LoanService loanService2 = new LoanService(new FineService());
        check("loadData returns true when files exist", data.loadData(auth2, catalog2, loanService2));
        check("Same number of people", auth2.obtainAllUsers().size() == auth.obtainAllUsers().size());
        check("Same number of materials", catalog2.obtainAllMaterials().size() == catalog.obtainAllMaterials().size());
        check("Same number of loans", loanService2.obtainAllLoans().size() == loanService.obtainAllLoans().size());

        boolean sameUsers = true;
        for (Person p : auth.obtainAllUsers()) {
            Person q = auth2.searchById(p.getId());
            sameUsers = sameUsers && q != null && q.getClass() == p.getClass() && q.getPasswordHash().equals(p.getPasswordHash());
            if (p instanceof User && q instanceof User) {
                User a = (User) p;
                User b = (User) q;
                sameUsers = sameUsers && a.getAccumulatedFine().equals(b.getAccumulatedFine())
                        && a.getActiveLoans() == b.getActiveLoans() && a.getLoanLimit() == b.getLoanLimit();
            }
        }
        check("Users: type, password hash, balances and active loans identical", sameUsers);
        check("Maya's fine survived (50.00)", ((User) auth2.searchById("U002")).getAccumulatedFine().equals(new BigDecimal("50.00")));

        boolean sameMaterials = true;
        for (Material m : catalog.obtainAllMaterials()) {
            Material n = catalog2.searchById(m.getId());
            sameMaterials = sameMaterials && n != null && n.getType().equals(m.getType())
                    && n.isAvailable() == m.isAvailable() && n.getDetails().equals(m.getDetails())
                    && n.getTitle().equals(m.getTitle());
        }
        check("Materials: type, details and availability identical", sameMaterials);

        boolean sameLoans = true;
        for (Loan l : loanService.obtainAllLoans()) {
            Loan k = loanService2.searchById(l.getId());
            sameLoans = sameLoans && k != null && k.getStatus() == l.getStatus()
                    && k.getStartDate().equals(l.getStartDate()) && k.getDueDate().equals(l.getDueDate())
                    && (k.getReturnDate() == null ? l.getReturnDate() == null : k.getReturnDate().equals(l.getReturnDate()))
                    && k.getUser().getId().equals(l.getUser().getId())
                    && k.getMaterial().getId().equals(l.getMaterial().getId());
        }
        check("Loans: dates (including empty returnDate) and statuses identical", sameLoans);
        check("Loans reference the loaded user instances", loanService2.searchById("LN-DEMO02").getUser() == auth2.searchById("U002"));

        // Malformed lines must be skipped (a warning is printed to System.err).
        try (FileWriter bad = new FileWriter(DataRepository.USERS_FILE, true)) {
            bad.write("USER,U777,Broken,broken@x.com,hash,notANumber,0,0.00\nUSER,only,three\n");
        }
        AuthService auth3 = new AuthService();
        LibraryCatalog catalog3 = new LibraryCatalog();
        LoanService loanService3 = new LoanService(new FineService());
        check("Malformed CSV lines are skipped safely",
                data.loadData(auth3, catalog3, loanService3) && auth3.obtainAllUsers().size() == auth.obtainAllUsers().size());
    }
}
