package siddhi;

/**
 * A customer who has registered with TripNest.
 *
 * Concepts: classes and objects, encapsulation (private fields with getters
 * and setters), constructors and the "this" keyword.
 */
public class Customer {

    private String name;
    private String email;
    private String phone;
    private String password;

    public Customer(String name, String email, String phone, String password) {
        // "this.name" is the field; "name" is the constructor parameter
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    // There is no getPassword(). Other classes can check a password but can
    // never read it. That is encapsulation: the class protects its own data.
    public boolean checkPassword(String password) {
        return this.password.equals(password);
    }

    /** Turns this customer into one line of data/customers.txt. */
    public String toFileLine() {
        return name + "|" + email + "|" + phone + "|" + password;
    }

    /** Rebuilds a customer from one line of data/customers.txt. */
    public static Customer fromFileLine(String line) {
        String[] parts = line.split("\\|", -1);
        return new Customer(parts[0], parts[1], parts[2], parts[3]);
    }

    @Override
    public String toString() {
        return name + " (" + email + ")";
    }
}
