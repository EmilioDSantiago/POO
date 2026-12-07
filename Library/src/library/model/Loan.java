package library.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** A loan of one material to one user. */
public class Loan {

    private String id;
    private User user;
    private Material material;
    private LocalDate startDate, dueDate, returnDate;
    private LoanStatus status;

    public Loan(String id, User user, Material material, LocalDate startDate, LocalDate dueDate) {
        this(id, user, material, startDate, dueDate, null, LoanStatus.ACTIVE);
    }

    public Loan(String id, User user, Material material, LocalDate startDate, LocalDate dueDate,
                LocalDate returnDate, LoanStatus status) {
        this.id = Person.requireText(id, "id");
        if (user == null || material == null || startDate == null || dueDate == null || status == null) {
            throw new IllegalArgumentException("user, material, startDate, dueDate and status cannot be null");
        }
        if (dueDate.isBefore(startDate)) {
            throw new IllegalArgumentException("dueDate cannot be before startDate");
        }
        if (returnDate != null && returnDate.isBefore(startDate)) {
            throw new IllegalArgumentException("returnDate cannot be before startDate");
        }
        if ((status == LoanStatus.RETURNED) != (returnDate != null)) {
            throw new IllegalArgumentException("Only RETURNED loans must have a returnDate");
        }
        this.user = user;
        this.material = material;
        this.startDate = startDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.status = status;
    }

    public long calculateDaysRemaining() {
        return this.status == LoanStatus.RETURNED ? 0 : ChronoUnit.DAYS.between(LocalDate.now(), this.dueDate);
    }

    public long calculateOverdueDays(LocalDate referenceDate) {
        if (referenceDate == null) {
            throw new IllegalArgumentException("referenceDate cannot be null");
        }
        return referenceDate.isAfter(this.dueDate) ? ChronoUnit.DAYS.between(this.dueDate, referenceDate) : 0;
    }

    public void registerReturn(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Return date cannot be null");
        }
        if (date.isBefore(this.startDate)) {
            throw new IllegalArgumentException("Return date cannot be before start date");
        }
        if (this.status == LoanStatus.RETURNED) {
            throw new IllegalArgumentException("Loan " + this.id + " is already returned");
        }
        this.returnDate = date;
        this.status = LoanStatus.RETURNED;
        this.material.setAvailable(true);
        this.user.decrementLoan();
    }

    public void updateStatus() {
        if (this.status == LoanStatus.ACTIVE && LocalDate.now().isAfter(this.dueDate)) {
            this.status = LoanStatus.OVERDUE;
        }
    }

    public String getId() {
        return this.id;
    }

    public User getUser() {
        return this.user;
    }

    public Material getMaterial() {
        return this.material;
    }

    public LocalDate getStartDate() {
        return this.startDate;
    }

    public LocalDate getDueDate() {
        return this.dueDate;
    }

    public LocalDate getReturnDate() {
        return this.returnDate;
    }

    public LoanStatus getStatus() {
        return this.status;
    }

    @Override
    public String toString() {
        return "Loan " + this.id + " [" + this.user.getId() + " -> " + this.material.getId() + ", "
                + this.status + ", due " + this.dueDate + "]";
    }
}
