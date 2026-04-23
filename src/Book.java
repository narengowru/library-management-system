/**
 * Represents a Book in the library.
 * Uses a static counter to auto-generate unique IDs.
 */
public class Book {

    private static int idCounter = 1; // Auto-increment ID

    private int    id;
    private String title;
    private String author;
    private String genre;
    private int    totalQuantity;
    private int    availableQuantity;

    public Book(String title, String author, String genre, int quantity) {
        this.id                = idCounter++;
        this.title             = title;
        this.author            = author;
        this.genre             = genre;
        this.totalQuantity     = quantity;
        this.availableQuantity = quantity;
    }

    // ---------- Getters ----------
    public int    getId()                { return id; }
    public String getTitle()             { return title; }
    public String getAuthor()            { return author; }
    public String getGenre()             { return genre; }
    public int    getTotalQuantity()     { return totalQuantity; }
    public int    getAvailableQuantity() { return availableQuantity; }

    // ---------- Setters ----------
    public void setTitle(String title)             { this.title = title; }
    public void setAuthor(String author)           { this.author = author; }
    public void setGenre(String genre)             { this.genre = genre; }
    public void setTotalQuantity(int qty)          { this.totalQuantity = qty; }
    public void setAvailableQuantity(int qty)      { this.availableQuantity = qty; }

    @Override
    public String toString() {
        return "[" + id + "] " + title + " by " + author + " (Available: " + availableQuantity + ")";
    }
}
