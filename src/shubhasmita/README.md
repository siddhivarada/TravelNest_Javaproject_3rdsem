# Shubhasmita: Trip Customization and Administration Module

You build trip customization, where customers change their hotel, transport and activities, and the admin section, where the travel agency manages packages and bookings.

The main [README](../../README.md) explains the whole project.

## Before you start

- Only edit files in `src/shubhasmita/`.
- The first line of every file in this folder must be `package shubhasmita;`
- Push to GitHub once a file compiles.
- Siddhi will add your panels to the main window in `Main.java`.

## Files

| File | What to build | Concepts to use |
|---|---|---|
| `TripCustomization.java` | Store the customer's choices: hotel, transport, number of travellers, number of days and extra activities. Calculate the extra cost. | Classes, objects, encapsulation, constructors, method overloading, enums |
| `Admin.java` | Store the admin's login details and check a login attempt. | Classes, encapsulation, constructors, conditional statements |
| `CustomizationPanel.java` | A screen for choosing hotel, transport, travellers, days and activities that shows the updated cost. | Swing, event handling, inheritance, methods |
| `AdminPanel.java` | The admin dashboard: manage destinations and packages, view bookings, update booking status, and see a summary of bookings and revenue. | Swing, ArrayList, object interaction, event handling |

## The choices a customer can make

- **Hotel:** Budget, Standard or Luxury
- **Transport:** Bus, Train or Flight
- **Number of travellers**
- **Number of days**
- **Extra activities:** Sightseeing, water sports or a cruise

## Tips for each file

**TripCustomization.java**
- Make the fields `private` and use getters and setters to access them.
- Use an `enum` for the hotel category (`BUDGET`, `STANDARD`, `LUXURY`). You can use another one for transport.
- Overload a method or constructor, for example `calculateExtraCost()` and `calculateExtraCost(int days)`.

**Admin.java**
- Make the username and password `private`.
- Write a method like `validateLogin(String user, String pass)` that uses `if`/`else` and returns `true` or `false`.

**CustomizationPanel.java**
- `extends JPanel`
- Use combo boxes for hotel and transport, spinners or text fields for travellers and days, and checkboxes for activities.
- When the customer changes something, use `TripCustomization` to recalculate the cost and show it.

**AdminPanel.java**
- `extends JPanel`
- Ask for a login first, using `Admin`.
- Add, update and remove destinations and packages through Shreyali's `PackageManager`.
- Show bookings in a table, change their status, and show total bookings and revenue, using Siddhi's `BookingManager`.

## Works with

- `AdminPanel` uses `shreyali.PackageManager` to manage destinations and packages.
- `AdminPanel` uses `siddhi.BookingManager` for bookings, status and revenue.
- Siddhi's `Booking` stores your `TripCustomization`, and the bill adds its extra cost. Keep its getters `public`.

### Methods Siddhi's code calls

Siddhi's booking code calls these methods on `TripCustomization`. Please keep these names, or the project won't compile:

| Method | What it's used for |
|---|---|
| `getTravellers()` | Number of travellers |
| `getDays()` | Number of days |
| `calculateExtraCost()` | Extra charges for the **whole group**: hotel, transport and activities |
| `getHotel()`, `getTransport()`, `isSightseeing()`, `isWaterSports()`, `isCruise()` | Writing "Your choices" on the bill, for example "Standard hotel, Bus, Sightseeing" |

The bill works out: package price × travellers + `calculateExtraCost()`, plus 5% GST.

### Methods you can use in AdminPanel

These are ready in `siddhi.BookingManager`:

| Method | What it does |
|---|---|
| `getAllBookings()` | Returns an `ArrayList<Booking>` with every booking |
| `updateStatus(String bookingId, Booking.Status status)` | Changes a booking's status and saves it. Put the call inside `try { ... } catch (BookingManager.BookingException e) { ... }` and show `e.getMessage()` if it fails. |
| `countBookings(Booking.Status status)` | How many bookings have that status |
| `getTotalRevenue()` | Total amount from all bookings that aren't cancelled |

For the bookings table, `siddhi.Booking` has these getters: `getBookingId()`, `getCustomerName()`, `getPackageName()`, `getTravelDate()`, `getTravellers()`, `getTotalAmount()` and `getStatus()`. `Booking.rupees(amount)` formats money as `₹19,320.00`, and `getBillText()` gives the full bill. `Booking.Status` has `CONFIRMED`, `COMPLETED` and `CANCELLED`.
