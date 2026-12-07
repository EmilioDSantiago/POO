package library.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** A library member who can borrow materials. */
public class User extends Person {

    public static final int DEFAULT_LOAN_LIMIT = 3;

    private int loanLimit;
    private int activeLoans;
    private BigDecimal accumulatedFine;

    public User(String id, String name, String email, String passwordHash, int loanLimit) {
        this(id, name, email, passwordHash, loanLimit, 0, new BigDecimal("0.00"));
    }

    public User(String id, String name, String email, String passwordHash, int loanLimit,
                int activeLoans, BigDecimal accumulatedFine) {
        super(id, name, email, passwordHash);
        if (loanLimit < 1) {
            throw new IllegalArgumentException("loanLimit must be at least 1");
        }
        if (activeLoans < 0) {
            throw new IllegalArgumentException("activeLoans cannot be negative");
        }
        if (accumulatedFine == null || accumulatedFine.signum() < 0) {
            throw new IllegalArgumentException("accumulatedFine cannot be null or negative");
        }
        this.loanLimit = loanLimit;
        this.activeLoans = activeLoans;
        this.accumulatedFine = accumulatedFine.setScale(2, RoundingMode.HALF_UP);
    }

    public void incrementLoan() {
        this.activeLoans++;
    }

    public void decrementLoan() {
        if (this.activeLoans == 0) {
            throw new IllegalStateException("User has no active loans to decrement");
        }
        this.activeLoans--;
    }

    public void addFine(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Fine amount cannot be null and must be greater than zero");
        }
        this.accumulatedFine = this.accumulatedFine.add(amount).setScale(2, RoundingMode.HALF_UP);
    }

    public void payDebt() {
        this.accumulatedFine = new BigDecimal("0.00");
    }

    public boolean hasDebt() {
        return this.accumulatedFine.signum() > 0;
    }

    public boolean canBorrow() {
        return this.activeLoans < this.loanLimit && !this.hasDebt();
    }

    public int getLoanLimit() {
        return this.loanLimit;
    }

    public int getActiveLoans() {
        return this.activeLoans;
    }

    public BigDecimal getAccumulatedFine() {
        return this.accumulatedFine;
    }
}
