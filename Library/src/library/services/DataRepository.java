package library.services;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.DateTimeException;
import java.time.LocalDate;

import library.model.Book;
import library.model.EBook;
import library.model.Librarian;
import library.model.Loan;
import library.model.LoanStatus;
import library.model.Magazine;
import library.model.Material;
import library.model.Person;
import library.model.User;

/** Saves and loads the whole system to and from the CSV files in the data/ folder. */
public class DataRepository {

    public static final String DATA_DIR = "data";
    public static final String USERS_FILE = DATA_DIR + "/users.csv";
    public static final String CATALOG_FILE = DATA_DIR + "/catalog.csv";
    public static final String LOANS_FILE = DATA_DIR + "/loans.csv";

    private static final String USERS_HEADER = "type,id,name,email,passwordHash,extra1,extra2,extra3";
    private static final String CATALOG_HEADER = "type,id,title,publisher,publicationYear,available,f1,f2,f3,f4,f5,f6,f7";
    private static final String LOANS_HEADER = "id,userId,materialId,startDate,dueDate,returnDate,status";

    public void saveData(AuthService auth, LibraryCatalog catalog, LoanService loanService) throws IOException {
        if (auth == null || catalog == null || loanService == null) {
            throw new IllegalArgumentException("auth, catalog and loanService cannot be null");
        }
        new File(DATA_DIR).mkdirs();
        try (PrintWriter out = new PrintWriter(new File(USERS_FILE), StandardCharsets.UTF_8)) {
            out.println(USERS_HEADER);
            for (Person p : auth.obtainAllUsers()) {
                out.println(this.personToCsv(p));
            }
            this.checkWrite(out, USERS_FILE);
        }
        try (PrintWriter out = new PrintWriter(new File(CATALOG_FILE), StandardCharsets.UTF_8)) {
            out.println(CATALOG_HEADER);
            for (Material m : catalog.obtainAllMaterials()) {
                out.println(this.materialToCsv(m));
            }
            this.checkWrite(out, CATALOG_FILE);
        }
        try (PrintWriter out = new PrintWriter(new File(LOANS_FILE), StandardCharsets.UTF_8)) {
            out.println(LOANS_HEADER);
            for (Loan l : loanService.obtainAllLoans()) {
                out.println(this.loanToCsv(l));
            }
            this.checkWrite(out, LOANS_FILE);
        }
    }

    public boolean loadData(AuthService auth, LibraryCatalog catalog, LoanService loanService) throws IOException {
        if (auth == null || catalog == null || loanService == null) {
            throw new IllegalArgumentException("auth, catalog and loanService cannot be null");
        }
        if (!new File(USERS_FILE).exists() || !new File(CATALOG_FILE).exists() || !new File(LOANS_FILE).exists()) {
            return false;
        }
        try (BufferedReader in = new BufferedReader(new FileReader(USERS_FILE, StandardCharsets.UTF_8))) {
            in.readLine();
            String line;
            for (int n = 2; (line = in.readLine()) != null; n++) {
                try {
                    if (!line.isBlank()) {
                        auth.registerPerson(this.csvToPerson(line.split(",", -1)));
                    }
                } catch (IllegalArgumentException | DateTimeException e) {
                    this.warn(USERS_FILE, n, e.getMessage());
                }
            }
        }
        try (BufferedReader in = new BufferedReader(new FileReader(CATALOG_FILE, StandardCharsets.UTF_8))) {
            in.readLine();
            String line;
            for (int n = 2; (line = in.readLine()) != null; n++) {
                try {
                    if (!line.isBlank()) {
                        catalog.registerMaterial(this.csvToMaterial(line.split(",", -1)));
                    }
                } catch (IllegalArgumentException | DateTimeException e) {
                    this.warn(CATALOG_FILE, n, e.getMessage());
                }
            }
        }
        try (BufferedReader in = new BufferedReader(new FileReader(LOANS_FILE, StandardCharsets.UTF_8))) {
            in.readLine();
            String line;
            for (int n = 2; (line = in.readLine()) != null; n++) {
                try {
                    if (!line.isBlank()) {
                        loanService.addExistingLoan(this.csvToLoan(line.split(",", -1), auth, catalog));
                    }
                } catch (IllegalArgumentException | DateTimeException e) {
                    this.warn(LOANS_FILE, n, e.getMessage());
                }
            }
        }
        return true;
    }

    public void loadDemoData(AuthService auth, LibraryCatalog catalog, LoanService loanService) {
        if (auth == null || catalog == null || loanService == null) {
            throw new IllegalArgumentException("auth, catalog and loanService cannot be null");
        }
        auth.registerPerson(new Librarian("B001", "Sarah Jenkins", "sarah@library.edu",
                AuthService.hashPassword("admin123"), "Morning"));
        User alex = new User("U001", "Alex Rivera", "alex@student.edu", AuthService.hashPassword("1234"), 3);
        User maya = new User("U002", "Maya Lin", "maya@student.edu", AuthService.hashPassword("1234"), 3);
        auth.registerPerson(alex);
        auth.registerPerson(maya);

        Material m1 = new Book("M001", "Clean Code", "Prentice Hall", 2008,
                "9780132350884", "Robert C. Martin", 464, "Software Engineering");
        Material m2 = new Book("M002", "Effective Java", "Addison-Wesley", 2018,
                "9780134685991", "Joshua Bloch", 416, "Programming");
        catalog.registerMaterial(m1);
        catalog.registerMaterial(m2);
        catalog.registerMaterial(new EBook("M003", "Introduction to Algorithms", "MIT Press", 2022,
                "9780262046305", "Thomas H. Cormen", 1312, "Computer Science",
                18.5, "PDF", "https://library.edu/ebooks/algorithms.pdf"));
        catalog.registerMaterial(new EBook("M004", "Head First Java", "O'Reilly Media", 2005,
                "9780596009205", "Kathy Sierra", 720, "Programming",
                12.3, "EPUB", "https://library.edu/ebooks/head-first-java.epub"));
        catalog.registerMaterial(new Magazine("M005", "National Geographic", "National Geographic Society", 2024,
                "0027-9358", 6, "June"));

        // Maya: one overdue loan (due 5 days ago) and one active loan due tomorrow.
        Loan overdue = new Loan("LN-DEMO01", maya, m1, LocalDate.now().minusDays(19), LocalDate.now().minusDays(5));
        Loan dueTomorrow = new Loan("LN-DEMO02", maya, m2, LocalDate.now().minusDays(13), LocalDate.now().plusDays(1));
        overdue.updateStatus();
        m1.setAvailable(false);
        m2.setAvailable(false);
        maya.incrementLoan();
        maya.incrementLoan();
        loanService.addExistingLoan(overdue);
        loanService.addExistingLoan(dueTomorrow);
    }

    private String personToCsv(Person p) {
        if (p instanceof User) {
            User u = (User) p;
            return String.join(",", "USER", u.getId(), u.getName(), u.getEmail(), u.getPasswordHash(),
                    String.valueOf(u.getLoanLimit()), String.valueOf(u.getActiveLoans()),
                    u.getAccumulatedFine().toPlainString());
        }
        return String.join(",", "LIBRARIAN", p.getId(), p.getName(), p.getEmail(), p.getPasswordHash(),
                ((Librarian) p).getShift(), "", "");
    }

    private String materialToCsv(Material m) {
        String common = String.join(",", m.getId(), m.getTitle(), m.getPublisher(),
                String.valueOf(m.getPublicationYear()), String.valueOf(m.isAvailable()));
        if (m instanceof EBook) {
            EBook e = (EBook) m;
            return String.join(",", "EBOOK", common, e.getIsbn(), e.getAuthor(), String.valueOf(e.getPageCount()),
                    e.getGenre(), String.valueOf(e.getSizeMB()), e.getFormat(), e.getUrl());
        }
        if (m instanceof Book) {
            Book b = (Book) m;
            return String.join(",", "BOOK", common, b.getIsbn(), b.getAuthor(), String.valueOf(b.getPageCount()),
                    b.getGenre(), "", "", "");
        }
        Magazine g = (Magazine) m;
        return String.join(",", "MAGAZINE", common, g.getIssn(), String.valueOf(g.getEdition()),
                g.getPublicationMonth(), "", "", "", "");
    }

    private String loanToCsv(Loan l) {
        return String.join(",", l.getId(), l.getUser().getId(), l.getMaterial().getId(),
                l.getStartDate().toString(), l.getDueDate().toString(),
                l.getReturnDate() == null ? "" : l.getReturnDate().toString(), l.getStatus().name());
    }

    private Person csvToPerson(String[] c) {
        if (c.length != 8) {
            throw new IllegalArgumentException("Expected 8 columns but found " + c.length);
        }
        if (c[0].equals("USER")) {
            return new User(c[1], c[2], c[3], c[4], Integer.parseInt(c[5]), Integer.parseInt(c[6]), new BigDecimal(c[7]));
        }
        if (c[0].equals("LIBRARIAN")) {
            return new Librarian(c[1], c[2], c[3], c[4], c[5]);
        }
        throw new IllegalArgumentException("Unknown person type '" + c[0] + "'");
    }

    private Material csvToMaterial(String[] c) {
        if (c.length != 13) {
            throw new IllegalArgumentException("Expected 13 columns but found " + c.length);
        }
        Material m;
        if (c[0].equals("BOOK")) {
            m = new Book(c[1], c[2], c[3], Integer.parseInt(c[4]), c[6], c[7], Integer.parseInt(c[8]), c[9]);
        } else if (c[0].equals("EBOOK")) {
            m = new EBook(c[1], c[2], c[3], Integer.parseInt(c[4]), c[6], c[7], Integer.parseInt(c[8]), c[9],
                    Double.parseDouble(c[10]), c[11], c[12]);
        } else if (c[0].equals("MAGAZINE")) {
            m = new Magazine(c[1], c[2], c[3], Integer.parseInt(c[4]), c[6], Integer.parseInt(c[7]), c[8]);
        } else {
            throw new IllegalArgumentException("Unknown material type '" + c[0] + "'");
        }
        if (!c[5].equals("true") && !c[5].equals("false")) {
            throw new IllegalArgumentException("available must be 'true' or 'false'");
        }
        m.setAvailable(Boolean.parseBoolean(c[5]));
        return m;
    }

    private Loan csvToLoan(String[] c, AuthService auth, LibraryCatalog catalog) {
        if (c.length != 7) {
            throw new IllegalArgumentException("Expected 7 columns but found " + c.length);
        }
        Person user = auth.searchById(c[1]);
        Material material = catalog.searchById(c[2]);
        if (!(user instanceof User) || material == null) {
            throw new IllegalArgumentException("Loan " + c[0] + " references an unknown user or material");
        }
        return new Loan(c[0], (User) user, material, LocalDate.parse(c[3]), LocalDate.parse(c[4]),
                c[5].isEmpty() ? null : LocalDate.parse(c[5]), LoanStatus.valueOf(c[6]));
    }

    private void checkWrite(PrintWriter out, String file) throws IOException {
        if (out.checkError()) {
            throw new IOException("Could not write " + file);
        }
    }

    private void warn(String file, int lineNumber, String reason) {
        System.err.println("WARNING: skipped " + file + " line " + lineNumber + ": " + reason);
    }
}
