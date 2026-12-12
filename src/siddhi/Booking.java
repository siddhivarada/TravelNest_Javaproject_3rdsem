package siddhi;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import shreyali.TravelPackage;
import shubhasmita.TripCustomization;

/**
 * One trip booked by a customer.
 *
 * Concepts:
 * - Objects as parameters: the constructor takes a Customer, a TravelPackage
 *   and a TripCustomization object.
 * - Enums: the booking status can only be CONFIRMED, COMPLETED or CANCELLED.
 * - Static members: the booking-number counter and the GST rate belong to
 *   the class, so every booking shares the same copy.
 */
public class Booking {

    /** The stages a booking can be in. */
    public enum Status {
        CONFIRMED, COMPLETED, CANCELLED
    }

    /** GST added to every bill (5%). */
    public static final double GST_RATE = 0.05;

    /** How dates are shown on screen and on the bill, for example 25 Dec 2026. */
    public static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);

    /** Gives each booking a unique number: TN1001, TN1002, ... */
    private static int nextNumber = 1001;

    private String bookingId;
    private String customerEmail;
    private String customerName;
    private String leadTraveller;
    private String phone;
    private String packageName;
    private String customizationDetails;
    private int travellers;
    private int days;
    private LocalDate travelDate;
    private LocalDate bookedOn;
    private double packageCost;
    private double extraCost;
    private Status status;

    /**
     * Creates a new booking. The customer, package and customization are
     * passed in as objects, and we copy the details we need to keep.
     */
    public Booking(Customer customer, TravelPackage travelPackage, TripCustomization customization,
                   String leadTraveller, String phone, LocalDate travelDate,
                   double packageCost, double extraCost) {
        this.bookingId = "TN" + nextNumber;
        nextNumber++;
        this.customerEmail = customer.getEmail();
        this.customerName = customer.getName();
        this.leadTraveller = leadTraveller;
        this.phone = phone;
        this.packageName = travelPackage.getName();
        this.customizationDetails = describeChoices(customization);
        this.travellers = customization.getTravellers();
        this.days = customization.getDays();
        this.travelDate = travelDate;
        this.bookedOn = LocalDate.now();
        this.packageCost = packageCost;
        this.extraCost = extraCost;
        this.status = Status.CONFIRMED;
    }

    /** Rebuilds a saved booking from the parts of one line in data/bookings.txt. */
    private Booking(String[] parts) {
        this.bookingId = parts[0];
        this.customerEmail = parts[1];
        this.customerName = parts[2];
        this.leadTraveller = parts[3];
        this.phone = parts[4];
        this.packageName = parts[5];
        this.customizationDetails = parts[6];
        this.travellers = Integer.parseInt(parts[7]);
        this.days = Integer.parseInt(parts[8]);
        this.travelDate = LocalDate.parse(parts[9]);
        this.bookedOn = LocalDate.parse(parts[10]);
        this.packageCost = Double.parseDouble(parts[11]);
        this.extraCost = Double.parseDouble(parts[12]);
        this.status = Status.valueOf(parts[13]);

        // New bookings must get a higher number than any saved booking
        int number = Integer.parseInt(bookingId.substring(2));
        if (number >= nextNumber) {
            nextNumber = number + 1;
        }
    }

    // ------------------------------------------------------------------
    // Money
    // ------------------------------------------------------------------

    public double getSubtotal() {
        return packageCost + extraCost;
    }

    public double getGst() {
        return getSubtotal() * GST_RATE;
    }

    public double getTotalAmount() {
        return getSubtotal() + getGst();
    }

    /**
     * A short summary of the customer's choices, for example
     * "Standard hotel, Bus, Sightseeing". Uses Shubhasmita's getters.
     */
    public static String describeChoices(TripCustomization customization) {
        StringBuilder text = new StringBuilder();
        text.append(niceName(customization.getHotel())).append(" hotel, ");
        text.append(niceName(customization.getTransport()));
        if (customization.isSightseeing()) {
            text.append(", Sightseeing");
        }
        if (customization.isWaterSports()) {
            text.append(", Water sports");
        }
        if (customization.isCruise()) {
            text.append(", Cruise");
        }
        return text.toString();
    }

    /** Turns an enum value like LUXURY into "Luxury". */
    private static String niceName(Enum<?> value) {
        if (value == null) {
            return "Any";
        }
        String name = value.name();
        return name.charAt(0) + name.substring(1).toLowerCase();
    }

    /** Formats an amount in rupees, for example ₹19,320.00 (₹ is the rupee sign). */
    public static String rupees(double amount) {
        return String.format("₹%,.2f", amount);
    }

    // ------------------------------------------------------------------
    // Status and dates
    // ------------------------------------------------------------------

    public LocalDate getEndDate() {
        return travelDate.plusDays(Math.max(days, 1) - 1);
    }

    /** True if the trip is confirmed and hasn't started yet (or starts today). */
    public boolean isUpcoming() {
        return status == Status.CONFIRMED && !travelDate.isBefore(LocalDate.now());
    }

    /** A booking can be cancelled up to the day before travel. */
    public boolean canBeCancelled() {
        return status == Status.CONFIRMED && travelDate.isAfter(LocalDate.now());
    }

    // No "public": only classes in the siddhi package (BookingManager) can
    // change the status, so every change goes through BookingManager and gets saved.
    void setStatus(Status status) {
        this.status = status;
    }

    /** Marks a confirmed trip as COMPLETED once its last day has passed. */
    void markCompletedIfOver() {
        if (status == Status.CONFIRMED && getEndDate().isBefore(LocalDate.now())) {
            status = Status.COMPLETED;
        }
    }

    // ------------------------------------------------------------------
    // Bill
    // ------------------------------------------------------------------

    /** The bill as plain text, ready to show in a text area. */
    public String getBillText() {
        String line = "-".repeat(46) + "\n";
        StringBuilder bill = new StringBuilder();
        bill.append("TRIPNEST - BOOKING BILL\n");
        bill.append(line);
        bill.append(detail("Booking ID", bookingId));
        bill.append(detail("Booked on", bookedOn.format(DATE_FORMAT)));
        bill.append(detail("Status", status.toString()));
        bill.append("\n");
        bill.append(detail("Customer", customerName));
        bill.append(detail("Lead traveller", leadTraveller));
        bill.append(detail("Phone", phone));
        bill.append("\n");
        bill.append(detail("Package", packageName));
        bill.append(detail("Your choices", customizationDetails));
        bill.append(detail("Travellers", String.valueOf(travellers)));
        bill.append(detail("Travel dates", travelDate.format(DATE_FORMAT) + " to " + getEndDate().format(DATE_FORMAT)));
        bill.append(detail("Duration", days + (days == 1 ? " day" : " days")));
        bill.append(line);
        bill.append(amount("Package cost", packageCost));
        bill.append(amount("Extras", extraCost));
        bill.append(amount("Subtotal", getSubtotal()));
        bill.append(amount("GST (" + Math.round(GST_RATE * 100) + "%)", getGst()));
        bill.append(line);
        bill.append(amount("TOTAL", getTotalAmount()));
        bill.append(line);
        bill.append("Payment was simulated. No real money was charged.\n");
        return bill.toString();
    }

    private static String detail(String label, String value) {
        return String.format("%-16s%s\n", label + ":", value);
    }

    private static String amount(String label, double value) {
        return String.format("%-30s%16s\n", label, rupees(value));
    }

    // ------------------------------------------------------------------
    // Saving to and loading from data/bookings.txt
    // ------------------------------------------------------------------

    public String toFileLine() {
        return String.join("|", bookingId, customerEmail, customerName, leadTraveller, phone,
                packageName, customizationDetails, String.valueOf(travellers), String.valueOf(days),
                travelDate.toString(), bookedOn.toString(), String.valueOf(packageCost),
                String.valueOf(extraCost), status.name());
    }

    public static Booking fromFileLine(String line) {
        return new Booking(line.split("\\|", -1));
    }

    // ------------------------------------------------------------------
    // Getters
    // ------------------------------------------------------------------

    public String getBookingId() {
        return bookingId;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getLeadTraveller() {
        return leadTraveller;
    }

    public String getPhone() {
        return phone;
    }

    public String getPackageName() {
        return packageName;
    }

    public String getCustomizationDetails() {
        return customizationDetails;
    }

    public int getTravellers() {
        return travellers;
    }

    public int getDays() {
        return days;
    }

    public LocalDate getTravelDate() {
        return travelDate;
    }

    public LocalDate getBookedOn() {
        return bookedOn;
    }

    public double getPackageCost() {
        return packageCost;
    }

    public double getExtraCost() {
        return extraCost;
    }

    public Status getStatus() {
        return status;
    }

    /** One line about the booking, used in the admin's booking list. */
    @Override
    public String toString() {
        return bookingId + "   |   " + packageName + "   |   " + customerName + "   |   "
                + travelDate.format(DATE_FORMAT) + "   |   " + rupees(getTotalAmount()) + "   |   " + status;
    }
}
