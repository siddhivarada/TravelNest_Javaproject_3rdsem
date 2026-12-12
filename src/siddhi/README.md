# Siddhi: Customer and Booking Module

**Role:** Integration lead

You build the customer side of TripNest: logging in, booking a trip, the bill and My Bookings. You also own `src/Main.java`, which starts the app. You'll use it to put everyone's work together and do the final testing.

The main [README](../../README.md) explains the whole project.

## Before you start

- Only edit files in `src/siddhi/` and `src/Main.java`.
- The first line of every file in this folder must be `package siddhi;`
- Push to GitHub once a file compiles.

## Files

| File | What to build | Concepts to use |
|---|---|---|
| `Customer.java` | Store customer details (name, email, password), with constructors, getters and setters. | Classes, objects, encapsulation, constructors, `this` |
| `Booking.java` | Store the booking ID, customer, package, customization, date and status. | Objects as parameters, enums, static members |
| `BookingManager.java` | Create, cancel, search and keep track of bookings. Update booking status, and calculate final bills and total revenue. | ArrayList, method overloading, exception handling, file handling, polymorphism |
| `CustomerPanel.java` | Login and registration, the customer dashboard, booking screens, the bill and My Bookings. | Swing, inheritance, event handling, objects, multithreading |

## Tips for each file

**Customer.java**
- Make the fields `private` and use getters and setters to access them.
- Use `this.name = name;` inside the constructor.

**Booking.java**
- Take a `Customer`, a `TravelPackage` and a `TripCustomization` as constructor parameters.
- Make the status an `enum`, for example `CONFIRMED`, `COMPLETED` and `CANCELLED`.
- Use a `static` counter to give each booking a unique ID.

**BookingManager.java**
- Keep all bookings in an `ArrayList<Booking>`.
- Overload the search method, for example search by booking ID and search by customer.
- Throw and catch an exception for an invalid or unavailable booking.
- Bill = package price × number of travellers + extra charges from `TripCustomization`, plus 5% GST.
- Call the package's price method through a `TravelPackage` reference. That's the polymorphism: each package type works out its own price.
- Give the admin screen methods to list all bookings, update a booking's status and get the total revenue.
- Save and load bookings and registered customers from files in the `data/` folder.

**CustomerPanel.java**
- `extends JPanel`
- Screens: login and register, then the dashboard, then the booking form, then the bill, plus My Bookings.
- Handle button clicks with `ActionListener`.
- Multithreading: when the customer confirms, start a `Thread` that shows "Processing payment…" for about 2 seconds, then shows the booking ID and bill. Update the screen with `SwingUtilities.invokeLater(...)`.

## Main.java (integration)

- Open the main window (`JFrame`).
- Add the panels from all three folders: `CustomerPanel`, `DestinationPanel`, `CustomizationPanel` and `AdminPanel`.
- Run the whole app and test it once everyone has pushed their work.

## Works with

- `Booking` uses `TravelPackage` from Shreyali's folder (`shreyali.TravelPackage`).
- `Booking` uses `TripCustomization` from Shubhasmita's folder (`shubhasmita.TripCustomization`).
- `AdminPanel` in Shubhasmita's folder uses your `BookingManager` to show bookings, change their status and show revenue.
