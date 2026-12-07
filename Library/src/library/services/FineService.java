package library.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import library.model.Loan;
import library.model.LoanStatus;
import library.model.User;

/** Calculates and applies fines for overdue loans. */
public class FineService {

    public static final BigDecimal DAILY_FINE_RATE = new BigDecimal("10.00");

    public BigDecimal calculateFine(Loan loan, LocalDate referenceDate) {
        if (loan == null || referenceDate == null) {
            throw new IllegalArgumentException("loan and referenceDate cannot be null");
        }
        return DAILY_FINE_RATE.multiply(BigDecimal.valueOf(loan.calculateOverdueDays(referenceDate)))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /** Only refreshes statuses and reports overdue loans; fines are charged once, on return. */
    public List<Loan> processFines(List<Loan> loans) {
        if (loans == null) {
            throw new IllegalArgumentException("loans cannot be null");
        }
        for (Loan loan : loans) {
            if (loan == null) {
                throw new IllegalArgumentException("loans cannot contain null elements");
            }
            loan.updateStatus();
        }
        return loans.stream().filter(l -> l.getStatus() == LoanStatus.OVERDUE).collect(Collectors.toList());
    }

    public BigDecimal applyReturnFine(Loan loan, LocalDate returnDate) {
        BigDecimal fine = this.calculateFine(loan, returnDate);
        if (fine.signum() > 0) {
            loan.getUser().addFine(fine);
        }
        return fine;
    }

    public void payDebt(User user) {
        if (user == null) {
            throw new IllegalArgumentException("user cannot be null");
        }
        user.payDebt();
    }
}
