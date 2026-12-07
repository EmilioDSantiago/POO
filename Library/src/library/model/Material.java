package library.model;

import java.time.LocalDate;

/** Base class for everything the library can lend. */
public abstract class Material {

    protected String id, title, publisher;
    protected int publicationYear;
    protected boolean available = true;

    public Material(String id, String title, String publisher, int publicationYear) {
        this.id = Person.requireText(id, "id");
        this.title = Person.requireText(title, "title");
        this.publisher = Person.requireText(publisher, "publisher");
        if (publicationYear < 1450 || publicationYear > LocalDate.now().getYear() + 1) {
            throw new IllegalArgumentException("publicationYear must be higher than year 1450 and " + (LocalDate.now().getYear() + 1) + " or lower");
        }
        this.publicationYear = publicationYear;
    }

    public String getId() {
        return this.id;
    }

    public String getTitle() {
        return this.title;
    }

    public String getPublisher() {
        return this.publisher;
    }

    public int getPublicationYear() {
        return this.publicationYear;
    }

    public boolean isAvailable() {
        return this.available;
    }

    public void setAvailable(boolean state) {
        this.available = state;
    }

    public abstract String getType();

    public abstract String getDetails();

    @Override
    public boolean equals(Object o) {
        return o instanceof Material && this.id.equals(((Material) o).id);
    }

    @Override
    public int hashCode() {
        return this.id.hashCode();
    }

    @Override
    public String toString() {
        return "[" + this.getType() + "] " + this.id + " - " + this.title + " (" + this.publicationYear + ") "
                + (this.available ? "Available" : "On loan");
    }
}
