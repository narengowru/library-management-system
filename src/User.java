import java.time.LocalDate;

/**
 * Represents a registered library member (User).
 */
public class User {

    private static int idCounter = 1;

    private int       id;
    private String    name;
    private String    email;
    private String    phone;
    private LocalDate registeredDate;

    public User(String name, String email, String phone) {
        this.id             = idCounter++;
        this.name           = name;
        this.email          = email;
        this.phone          = phone;
        this.registeredDate = LocalDate.now();
    }

    // ---------- Getters ----------
    public int       getId()             { return id; }
    public String    getName()           { return name; }
    public String    getEmail()          { return email; }
    public String    getPhone()          { return phone; }
    public LocalDate getRegisteredDate() { return registeredDate; }

    // ---------- Setters ----------
    public void setName(String name)   { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }

    @Override
    public String toString() {
        return "[" + id + "] " + name;
    }
}
