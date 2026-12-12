package siddhi;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import shreyali.TravelPackage;
import shubhasmita.TripCustomization;

/**
 * Keeps track of all customers and bookings, works out bills, and saves
 * everything to text files in the data/ folder.
 *
 * Concepts:
 * - ArrayList: the lists of customers and bookings.
 * - Method overloading: two search() methods with different parameters.
 * - Exception handling: BookingException, try/catch, try-with-resources.
 * - File handling: reading and writing data/customers.txt and data/bookings.txt.
 * - Polymorphism: calculatePrice() is called on a TravelPackage reference,
 *   and Java runs the Budget, Standard or Luxury version automatically.
 */
public class BookingManager {

    /**
     * Our own exception for anything that goes wrong with an account or a
     * booking. Its message is written so it can be shown straight to the user.
     * Other classes use it with: import siddhi.BookingManager.BookingException;
     */
    public static class BookingException extends Exception {
        public BookingException(String message) {
            super(message);
        }
    }

    private static final String CUSTOMERS_FILE = "data/customers.txt";
    private static final String BOOKINGS_FILE = "data/bookings.txt";

    /** A ready-made account, so the app can be tried straight away. */
    public static final String DEMO_EMAIL = "demo@tripnest.in";
    public static final String DEMO_PASSWORD = "demo123";

    private final ArrayList<Customer> customers = new ArrayList<>();
    private final ArrayList<Booking> bookings = new ArrayList<>();

    /** Loads any saved customers and bookings when the app starts. */
    public BookingManager() {
        loadCustomers();
        loadBookings();
        if (findCustomer(DEMO_EMAIL) == null) {
            customers.add(new Customer("Demo User", DEMO_EMAIL, "9876543210", DEMO_PASSWORD));
            try {
                saveCustomers();
            } catch (BookingException e) {
                System.err.println(e.getMessage());
            }
        }
    }

    // ==================================================================
    // Customers: register and log in
    // ==================================================================

    public Customer registerCustomer(String name, String email, String phone, String password)
            throws BookingException {
        name = clean(name);
        email = clean(email).toLowerCase();
        phone = clean(phone);

        if (name.isEmpty()) {
            throw new BookingException("Please enter your name.");
        }
        if (!email.contains("@") || !email.contains(".")) {
            throw new BookingException("Please enter a valid email address.");
        }
        if (!isValidPhone(phone)) {
            throw new BookingException("Please enter a 10-digit phone number.");
        }
        if (password == null || password.length() < 4) {
            throw new BookingException("Your password must have at least 4 characters.");
        }
        if (password.contains("|")) {
            throw new BookingException("Your password can't contain the | character.");
        }
        if (findCustomer(email) != null) {
            throw new BookingException("An account with this email already exists. Please log in.");
        }

        Customer customer = new Customer(name, email, phone, password);
        customers.add(customer);
        saveCustomers();
        return customer;
    }

    public Customer login(String email, String password) throws BookingException {
        Customer customer = findCustomer(clean(email));
        if (customer == null || !customer.checkPassword(password)) {
            throw new BookingException("Incorrect email or password.");
        }
        return customer;
    }

    private Customer findCustomer(String email) {
        for (Customer customer : customers) {
            if (customer.getEmail().equalsIgnoreCase(email)) {
                return customer;
            }
        }
        return null;
    }

    // ==================================================================
    // Bills
    // ==================================================================

    /** Package cost for the whole group (price for one person x travellers). */
    public double calculatePackageCost(TravelPackage travelPackage, TripCustomization customization) {
        // Polymorphism: travelPackage may really be a Budget, Standard or Luxury
        // package. Java calls the matching calculatePrice() automatically.
        return travelPackage.calculatePrice() * customization.getTravellers();
    }

    /** The final amount: package cost + extras from the customization + GST. */
    public double calculateBill(TravelPackage travelPackage, TripCustomization customization) {
        double subtotal = calculatePackageCost(travelPackage, customization)
                + customization.calculateExtraCost();
        return subtotal + subtotal * Booking.GST_RATE;
    }

    // ==================================================================
    // Bookings
    // ==================================================================

    /**
     * Checks the booking details before payment starts.
     * Throws a BookingException with a clear message if anything is wrong.
     */
    public void checkBookingDetails(Customer customer, TravelPackage travelPackage,
                                    TripCustomization customization, String leadTraveller,
                                    String phone, LocalDate travelDate) throws BookingException {
        if (customer == null) {
            throw new BookingException("Please log in before booking a trip.");
        }
        if (travelPackage == null) {
            throw new BookingException("Please choose a travel package first.");
        }
        if (customization == null) {
            throw new BookingException("Please customize your trip first.");
        }
        if (customization.getTravellers() < 1) {
            throw new BookingException("A booking needs at least one traveller.");
        }
        if (clean(leadTraveller).isEmpty()) {
            throw new BookingException("Please enter the lead traveller's name.");
        }
        if (!isValidPhone(clean(phone))) {
            throw new BookingException("Please enter a 10-digit phone number.");
        }
        if (travelDate == null || !travelDate.isAfter(LocalDate.now())) {
            throw new BookingException("The travel date must be after today.");
        }
    }

    /** Creates the booking, adds it to the list and saves it. */
    public Booking createBooking(Customer customer, TravelPackage travelPackage,
                                 TripCustomization customization, String leadTraveller,
                                 String phone, LocalDate travelDate) throws BookingException {
        checkBookingDetails(customer, travelPackage, customization, leadTraveller, phone, travelDate);

        double packageCost = calculatePackageCost(travelPackage, customization);
        double extraCost = customization.calculateExtraCost();
        Booking booking = new Booking(customer, travelPackage, customization,
                clean(leadTraveller), clean(phone), travelDate, packageCost, extraCost);

        bookings.add(booking);
        saveBookings();
        return booking;
    }

    /** Finds one booking by its ID. (Overloaded: see search(Customer) below.) */
    public Booking search(String bookingId) throws BookingException {
        for (Booking booking : bookings) {
            if (booking.getBookingId().equalsIgnoreCase(bookingId.trim())) {
                return booking;
            }
        }
        throw new BookingException("No booking found with ID " + bookingId + ".");
    }

    /** Finds all bookings made by one customer, newest first. (Overloaded.) */
    public ArrayList<Booking> search(Customer customer) {
        ArrayList<Booking> result = new ArrayList<>();
        for (int i = bookings.size() - 1; i >= 0; i--) {
            Booking booking = bookings.get(i);
            if (booking.getCustomerEmail().equalsIgnoreCase(customer.getEmail())) {
                result.add(booking);
            }
        }
        return result;
    }

    public void cancelBooking(String bookingId) throws BookingException {
        Booking booking = search(bookingId);
        if (booking.getStatus() == Booking.Status.CANCELLED) {
            throw new BookingException("Booking " + bookingId + " is already cancelled.");
        }
        if (!booking.canBeCancelled()) {
            throw new BookingException("Only upcoming trips can be cancelled, up to the day before travel.");
        }
        booking.setStatus(Booking.Status.CANCELLED);
        saveBookings();
    }

    // ==================================================================
    // For the admin section (Shubhasmita's AdminPanel)
    // ==================================================================

    /** A copy of every booking, so the admin screen can't change the list by mistake. */
    public ArrayList<Booking> getAllBookings() {
        return new ArrayList<>(bookings);
    }

    public void updateStatus(String bookingId, Booking.Status newStatus) throws BookingException {
        Booking booking = search(bookingId);
        booking.setStatus(newStatus);
        saveBookings();
    }

    public int countBookings(Booking.Status status) {
        int count = 0;
        for (Booking booking : bookings) {
            if (booking.getStatus() == status) {
                count++;
            }
        }
        return count;
    }

    /** Total money from all bookings that aren't cancelled. */
    public double getTotalRevenue() {
        double total = 0;
        for (Booking booking : bookings) {
            if (booking.getStatus() != Booking.Status.CANCELLED) {
                total += booking.getTotalAmount();
            }
        }
        return total;
    }

    // ==================================================================
    // File handling
    // ==================================================================

    private void saveCustomers() throws BookingException {
        ArrayList<String> lines = new ArrayList<>();
        for (Customer customer : customers) {
            lines.add(customer.toFileLine());
        }
        writeLines(CUSTOMERS_FILE, lines);
    }

    private void saveBookings() throws BookingException {
        ArrayList<String> lines = new ArrayList<>();
        for (Booking booking : bookings) {
            lines.add(booking.toFileLine());
        }
        writeLines(BOOKINGS_FILE, lines);
    }

    private void loadCustomers() {
        for (String line : readLines(CUSTOMERS_FILE)) {
            try {
                customers.add(Customer.fromFileLine(line));
            } catch (RuntimeException e) {
                System.err.println("Skipping a damaged line in " + CUSTOMERS_FILE);
            }
        }
    }

    private void loadBookings() {
        for (String line : readLines(BOOKINGS_FILE)) {
            try {
                Booking booking = Booking.fromFileLine(line);
                booking.markCompletedIfOver();
                bookings.add(booking);
            } catch (RuntimeException e) {
                System.err.println("Skipping a damaged line in " + BOOKINGS_FILE);
            }
        }
    }

    private void writeLines(String fileName, ArrayList<String> lines) throws BookingException {
        File file = new File(fileName);
        file.getParentFile().mkdirs();   // creates the data/ folder if it is missing

        // try-with-resources closes the file automatically, even if an error happens
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            throw new BookingException("Could not save " + fileName + ": " + e.getMessage());
        }
    }

    private ArrayList<String> readLines(String fileName) {
        ArrayList<String> lines = new ArrayList<>();
        File file = new File(fileName);
        if (!file.exists()) {
            return lines;   // first time the app runs: nothing saved yet
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) {
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            System.err.println("Could not read " + fileName + ": " + e.getMessage());
        }
        return lines;
    }

    // ==================================================================
    // Small helpers
    // ==================================================================

    private static boolean isValidPhone(String phone) {
        return phone.matches("\\d{10}");
    }

    /** Trims spaces and removes "|", which we use to separate values in the files. */
    private static String clean(String text) {
        if (text == null) {
            return "";
        }
        return text.trim().replace("|", "/");
    }
}
