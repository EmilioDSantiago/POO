package library.model;

/** Base class for everyone who can log in to the library system. */
public abstract class Person {

    protected String id, name, email, passwordHash;

    public Person(String id, String name, String email, String passwordHash) {
        this.id = Person.requireText(id, "id");
        this.name = Person.requireText(name, "name");
        this.email = Person.requireText(email, "email");
        if (!email.contains("@") || !email.contains(".")) {
            throw new IllegalArgumentException("email must contain '@' and '.'");
        }
        this.passwordHash = Person.requireText(passwordHash, "passwordHash");
    }

    /**
     * Shared CSV-safe validation: rejects null, blank, or text containing ',', '\n' or '\r'.
     * Returns the same text so it can be used directly in assignments.
     * As is static, it can be used in other classes as well,
     * and is used in the constructor to validate the fields of this class.
     */
    public static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be null or blank");
        }
        if (value.contains(",") || value.contains("\n") || value.contains("\r")) {
            throw new IllegalArgumentException(fieldName + " cannot contain commas or line breaks");
        }
        return value;
    }

    public boolean login(String passwordHashToCheck) {
        return this.passwordHash.equals(passwordHashToCheck);
    }

    public String getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public String getEmail() {
        return this.email;
    }

    public String getPasswordHash() {
        return this.passwordHash;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Person && this.id.equals(((Person) o).id);
    }

    @Override
    public int hashCode() {
        return this.id.hashCode();
    }

    @Override
    public String toString() {
        return this.id + " - " + this.name + " <" + this.email + ">";
    }
}
