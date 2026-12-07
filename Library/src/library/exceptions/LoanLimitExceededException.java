package library.exceptions;

/** Thrown when a user already has the maximum number of active loans. */
public class LoanLimitExceededException extends Exception {

    private static final long serialVersionUID = 1L;

    public LoanLimitExceededException(String message) {
        super(message);
    }
}
