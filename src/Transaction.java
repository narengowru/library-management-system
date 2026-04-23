import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Represents a book issue/return transaction.
 * Tracks issue date, due date, return date, and calculates late fines.
 */
public class Transaction {

    public enum Status { ISSUED, RETURNED }

    private static int idCounter = 1;

    public static final double FINE_PER_DAY     = 5.0;  // Rs. 5 per day overdue
    public static final int    LOAN_PERIOD_DAYS = 14;   // 2-week loan period

    private int       id;
    private int       bookId;
    private int       userId;
    private String    bookTitle;
    private String    userName;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private Status    status;
    private double    fine;

    public Transaction(int bookId, int userId, String bookTitle, String userName) {
        this.id        = idCounter++;
        this.bookId    = bookId;
        this.userId    = userId;
        this.bookTitle = bookTitle;
        this.userName  = userName;
        this.issueDate = LocalDate.now();
        this.dueDate   = LocalDate.now().plusDays(LOAN_PERIOD_DAYS);
        this.status    = Status.ISSUED;
        this.fine      = 0.0;
    }

    /**
     * Marks the book as returned and calculates any late fine.
     * @return the fine amount (0 if returned on time)
     */
    public double processReturn() {
        this.returnDate = LocalDate.now();
        this.status     = Status.RETURNED;

        long daysLate = ChronoUnit.DAYS.between(dueDate, returnDate);
        if (daysLate > 0) {
            this.fine = daysLate * FINE_PER_DAY;
        }
        return this.fine;
    }

    // ---------- Getters ----------
    public int       getId()        { return id; }
    public int       getBookId()    { return bookId; }
    public int       getUserId()    { return userId; }
    public String    getBookTitle() { return bookTitle; }
    public String    getUserName()  { return userName; }
    public LocalDate getIssueDate() { return issueDate; }
    public LocalDate getDueDate()   { return dueDate; }
    public LocalDate getReturnDate(){ return returnDate; }
    public Status    getStatus()    { return status; }
    public double    getFine()      { return fine; }
}
