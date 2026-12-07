package library.model;

/** A digital book: a Book with file information. */
public class EBook extends Book {

    private double sizeMB;
    private String format, url;

    public EBook(String id, String title, String publisher, int publicationYear,
                 String isbn, String author, int pageCount, String genre,
                 double sizeMB, String format, String url) {
        super(id, title, publisher, publicationYear, isbn, author, pageCount, genre);
        if (!(sizeMB > 0) || Double.isInfinite(sizeMB)) {
            throw new IllegalArgumentException("sizeMB must be a finite number greater than zero");
        }
        this.sizeMB = sizeMB;
        this.format = Person.requireText(format, "format");
        this.url = Person.requireText(url, "url");
        if (!url.contains(".")) {
            throw new IllegalArgumentException("url must contain '.'");
        }
    }

    public double getSizeMB() {
        return this.sizeMB;
    }

    public String getFormat() {
        return this.format;
    }

    public String getUrl() {
        return this.url;
    }

    @Override
    public String getType() {
        return "EBook";
    }

    @Override
    public String getDetails() {
        return super.getDetails() + " | " + this.format + " (" + this.sizeMB + " MB)";
    }
}
