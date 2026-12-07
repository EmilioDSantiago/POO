package library.exceptions;

/** Thrown when a user tries to borrow while having an unpaid fine. */
public class PendingDebtException extends Exception {

    private static final long serialVersionUID = 1L;

    public PendingDebtException(String message) {
        super(message);
    }
}
