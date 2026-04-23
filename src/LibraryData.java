import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Central data store for the Library Management System.
 * Uses static ArrayLists to hold all Books, Users, and Transactions in memory.
 * In a real application, this would talk to a database (JDBC).
 */
public class LibraryData {

    private static List<Book>        books        = new ArrayList<>();
    private static List<User>        users        = new ArrayList<>();
    private static List<Transaction> transactions = new ArrayList<>();

    // ----------------------------------------------------------------
    // Static initializer: pre-load sample data so the app isn't empty
    // ----------------------------------------------------------------
    static {
        books.add(new Book("The Great Gatsby",           "F. Scott Fitzgerald", "Fiction",    3));
        books.add(new Book("To Kill a Mockingbird",      "Harper Lee",          "Fiction",    2));
        books.add(new Book("Clean Code",                 "Robert C. Martin",    "Technology", 4));
        books.add(new Book("Design Patterns",            "Gang of Four",        "Technology", 2));
        books.add(new Book("Java: The Complete Reference","Herbert Schildt",    "Technology", 5));
        books.add(new Book("1984",                       "George Orwell",       "Fiction",    3));
        books.add(new Book("Thinking in Java",           "Bruce Eckel",         "Technology", 2));

        users.add(new User("Alice Johnson", "alice@example.com", "9876543210"));
        users.add(new User("Bob Smith",     "bob@example.com",   "9876543211"));
        users.add(new User("Charlie Brown", "charlie@email.com", "9876543212"));
    }

    // ================================================================
    //  BOOK OPERATIONS
    // ================================================================

    public static List<Book> getAllBooks() { return books; }

    public static void addBook(Book book) { books.add(book); }

    public static boolean removeBook(int bookId) {
        return books.removeIf(b -> b.getId() == bookId);
    }

    public static Book findBookById(int id) {
        return books.stream()
                    .filter(b -> b.getId() == id)
                    .findFirst()
                    .orElse(null);
    }

    /** Search books by title, author, or genre (case-insensitive). */
    public static List<Book> searchBooks(String query) {
        String q = query.toLowerCase().trim();
        if (q.isEmpty()) return new ArrayList<>(books);
        return books.stream()
                    .filter(b -> b.getTitle().toLowerCase().contains(q)
                              || b.getAuthor().toLowerCase().contains(q)
                              || b.getGenre().toLowerCase().contains(q))
                    .collect(Collectors.toList());
    }

    // ================================================================
    //  USER OPERATIONS
    // ================================================================

    public static List<User> getAllUsers() { return users; }

    public static void addUser(User user) { users.add(user); }

    public static boolean removeUser(int userId) {
        return users.removeIf(u -> u.getId() == userId);
    }

    public static User findUserById(int id) {
        return users.stream()
                    .filter(u -> u.getId() == id)
                    .findFirst()
                    .orElse(null);
    }

    // ================================================================
    //  TRANSACTION OPERATIONS
    // ================================================================

    public static List<Transaction> getAllTransactions() { return transactions; }

    /** Returns only the currently-issued (not yet returned) transactions. */
    public static List<Transaction> getActiveTransactions() {
        return transactions.stream()
                           .filter(t -> t.getStatus() == Transaction.Status.ISSUED)
                           .collect(Collectors.toList());
    }

    /**
     * Issues a book to a user.
     * @return "SUCCESS" on success, or an error message string starting with "ERROR:"
     */
    public static String issueBook(int bookId, int userId) {
        Book book = findBookById(bookId);
        User user = findUserById(userId);

        if (book == null) return "ERROR: Book not found!";
        if (user == null) return "ERROR: User not found!";
        if (book.getAvailableQuantity() <= 0) return "ERROR: No copies available!";

        // Prevent issuing the same book twice to the same user
        boolean alreadyHas = transactions.stream()
                .anyMatch(t -> t.getBookId() == bookId
                            && t.getUserId() == userId
                            && t.getStatus() == Transaction.Status.ISSUED);
        if (alreadyHas) return "ERROR: User already has this book issued!";

        book.setAvailableQuantity(book.getAvailableQuantity() - 1);
        transactions.add(new Transaction(bookId, userId, book.getTitle(), user.getName()));
        return "SUCCESS";
    }

    /**
     * Returns a book by transaction ID.
     * @return the fine amount, or -1 if transaction not found / already returned.
     */
    public static double returnBook(int transactionId) {
        Transaction t = transactions.stream()
                .filter(tr -> tr.getId() == transactionId
                           && tr.getStatus() == Transaction.Status.ISSUED)
                .findFirst()
                .orElse(null);

        if (t == null) return -1;

        // Give back the copy to the book inventory
        Book book = findBookById(t.getBookId());
        if (book != null) {
            book.setAvailableQuantity(book.getAvailableQuantity() + 1);
        }

        return t.processReturn(); // calculates and stores fine
    }

    // ================================================================
    //  DASHBOARD STATS
    // ================================================================

    public static int  getTotalBooks()      { return books.size(); }
    public static int  getTotalUsers()      { return users.size(); }
    public static long getIssuedBookCount() {
        return transactions.stream()
                           .filter(t -> t.getStatus() == Transaction.Status.ISSUED)
                           .count();
    }
}
