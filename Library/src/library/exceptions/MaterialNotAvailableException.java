package library.exceptions;

/** Thrown when a material is loaned out and the requested operation needs it available. */
public class MaterialNotAvailableException extends Exception {

    private static final long serialVersionUID = 1L;

    public MaterialNotAvailableException(String message) {
        super(message);
    }
}
