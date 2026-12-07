package library.model;

/** A library staff member. Pure entity: no catalog or reporting logic. */
public class Librarian extends Person {

    private String shift;

    public Librarian(String id, String name, String email, String passwordHash, String shift) {
        super(id, name, email, passwordHash);
        this.shift = Person.requireText(shift, "shift");
    }

    public String getShift() {
        return this.shift;
    }
}
