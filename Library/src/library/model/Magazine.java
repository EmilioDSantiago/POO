package library.model;

/** A periodical publication. */
public class Magazine extends Material {

    private String issn, publicationMonth;
    private int edition;

    public Magazine(String id, String title, String publisher, int publicationYear,
                    String issn, int edition, String publicationMonth) {
        super(id, title, publisher, publicationYear);
        this.issn = Person.requireText(issn, "issn");
        if (edition <= 0) {
            throw new IllegalArgumentException("edition must be greater than zero");
        }
        this.edition = edition;
        this.publicationMonth = Person.requireText(publicationMonth, "publicationMonth");
    }

    public String getIssn() {
        return this.issn;
    }

    public String getPublicationMonth() {
        return this.publicationMonth;
    }

    public int getEdition() {
        return this.edition;
    }

    @Override
    public String getType() {
        return "Magazine";
    }

    @Override
    public String getDetails() {
        return "Ed. " + this.edition + " (" + this.publicationMonth + ") | ISSN: " + this.issn;
    }
}
