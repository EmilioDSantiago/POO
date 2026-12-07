package library.model;

/** A printed book. */
public class Book extends Material {

    private String isbn, author, genre;
    private int pageCount;

    public Book(String id, String title, String publisher, int publicationYear,
                String isbn, String author, int pageCount, String genre) {
        super(id, title, publisher, publicationYear);
        this.isbn = Person.requireText(isbn, "isbn");
        this.author = Person.requireText(author, "author");
        if (pageCount <= 0) {
            throw new IllegalArgumentException("pageCount must be greater than zero");
        }
        this.pageCount = pageCount;
        this.genre = Person.requireText(genre, "genre");
    }

    public String getIsbn() {
        return this.isbn;
    }

    public String getAuthor() {
        return this.author;
    }

    public String getGenre() {
        return this.genre;
    }

    public int getPageCount() {
        return this.pageCount;
    }

    @Override
    public String getType() {
        return "Book";
    }

    @Override
    public String getDetails() {
        return "Author: " + this.author + " | ISBN: " + this.isbn + " | " + this.genre;
    }
}
