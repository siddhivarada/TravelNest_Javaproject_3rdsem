# TripNest

A Java Swing desktop app where people can explore tourist destinations, choose a travel package, customize their trip and book their holiday, all in one place.

## 1. What is TripNest?

Today, people often visit several websites or call travel agencies to compare destinations, hotels, transport and costs. TripNest brings all of this together in one app.

**Example:** Someone wants a holiday in Goa. They open TripNest, explore Goa, look at the available packages, pick one, choose their hotel and transport, see the total cost and confirm the booking.

The app also has an **admin section**, where the travel agency manages destinations, packages, prices and customer bookings.

> In short, TripNest is a small digital travel agency. Customers plan and book trips, and the admin manages packages and bookings.

## 2. Why are we building it?

1. To give people a simple way to explore travel destinations.
2. To let customers view and compare travel packages.
3. To let customers customize their travel plans.
4. To calculate the total trip cost automatically.
5. To keep customer booking details and booking history.
6. To let admins manage travel packages and bookings.
7. To practise the Java concepts from our syllabus in a real-world app.

## 3. How does it work?

There are two kinds of users:

| User | What they do |
|---|---|
| **Customer** | Explores, customizes and books trips |
| **Administrator** | Manages destinations, packages and bookings |

### A. Customer side

**Step 1: Register or log in.** New customers create an account with their name, email and password. Existing customers log in.

**Step 2: Explore destinations.** After logging in, the customer sees destinations such as Goa, Manali and Kerala. Each destination shows:
- its name and image
- a short description
- the travel packages available, with duration and price

**Step 3: Choose a travel package.** For example, choosing Goa shows:

| Package | Duration | Starting price |
|---|---|---|
| Budget Goa Trip | 3 days | ₹5,000 |
| Standard Goa Trip | 4 days | ₹8,000 |
| Luxury Goa Trip | 5 days | ₹15,000 |

*These are sample prices for the project.*

**Step 4: Customize the trip.** This is one of TripNest's main features. Customers aren't stuck with a fixed package. They can choose:
- **Hotel:** Budget, Standard or Luxury
- **Transport:** Bus, Train or Flight
- **Number of travellers**
- **Number of days**
- **Extra activities:** Sightseeing, water sports or a cruise

The app recalculates the cost as they choose.

**Step 5: Book and pay.**
- Enter the travellers' details.
- Review the chosen package.
- The app calculates the final amount.
- Confirm the booking.
- The app creates a unique booking ID and shows a booking confirmation and bill.

Payment is simulated. There is no real payment gateway.

**Step 6: My Bookings.** Customers can see:
- upcoming trips and past bookings
- booking IDs and amounts
- each booking's status
- cancellation options, where allowed

### B. Admin side

The admin can:
1. Log in through the admin section.
2. Add new destinations.
3. Add new travel packages.
4. Update package descriptions and prices.
5. Remove packages that are no longer available.
6. View customer bookings.
7. Update a booking's status.
8. See a simple summary of bookings and revenue.

For example, when the admin adds a new Kerala package, customers see it in the destinations and packages section.

## 4. A full example

A customer plans a Goa holiday:

1. **Destination:** Goa
2. **Package:** Standard Goa Trip, ₹8,000 per person
3. **Customization:** 2 travellers, Standard hotel, bus transport, sightseeing
4. **Price:** The app adds up the package cost and any extra charges.
5. **Confirmation:** The app creates a booking ID and shows the bill.
6. **History:** Later, the customer finds this Goa booking under My Bookings.

## 5. Technologies

| Technology | What we use it for |
|---|---|
| Java | Main programming language |
| Java Swing | The graphical user interface |
| VS Code | Writing and running the code |
| JDK 21 or later | Compiling and running the code |
| File handling | Storing package and booking records |
| Git and GitHub | Sharing code and working as a team |

The first version uses files instead of a database. This keeps the project manageable and shows clearly how the data is stored.

> Everyone should write code that works on **JDK 21**, even if they have a newer JDK installed. The `--release 21` option in the compile command below checks this.

## 6. OOP and Java concepts, file by file

Every concept below is in the real code. Each of us should be able to point to the concepts in our own files during the viva.

### Quick guide: which file to open for each concept

If the examiner asks "show me inheritance" (or any other concept), open the file and line in this table. The links open the file at that line on GitHub and in VS Code.

> The line numbers match the code as it is now. If you edit a file, check its line numbers again before the viva.

#### OOP concepts

| # | Concept | Open this file | What to show there | Whose file |
|---|---|---|---|---|
| 1 | Class and object | [Booking.java:19](src/siddhi/Booking.java#L19), then [BookingManager.java:175](src/siddhi/BookingManager.java#L175) | `public class Booking` is the class (the blueprint). `new Booking(...)` creates an object from it. | Siddhi |
| 2 | Encapsulation | [Customer.java:11](src/siddhi/Customer.java#L11) | The fields are `private`. [Line 54](src/siddhi/Customer.java#L54) has `checkPassword()`, and there is no `getPassword()`, so no other class can read a password. | Siddhi |
| 3 | Constructor and `this` | [Customer.java:16](src/siddhi/Customer.java#L16) | `this.name = name;` means "my field = the parameter". | Siddhi |
| 4 | Constructor overloading | [Booking.java:55](src/siddhi/Booking.java#L55) and [Booking.java:76](src/siddhi/Booking.java#L76) | Two constructors: one for a new booking, one (`private`) for a booking loaded from the file. | Siddhi |
| 5 | Constructor chaining `this(...)` | [TripCustomization.java:35](src/shubhasmita/TripCustomization.java#L35) | `TripCustomization()` calls the other constructor with `this(HotelCategory.BUDGET, TransportType.BUS, 1, 1)`. Also [AdminPanel.java:49](src/shubhasmita/AdminPanel.java#L49). | Shubhasmita |
| 6 | Inheritance | [TravelPackage.java:92](src/shreyali/TravelPackage.java#L92) | `class BudgetPackage extends TravelPackage`. Standard is at [line 113](src/shreyali/TravelPackage.java#L113), Luxury at [line 134](src/shreyali/TravelPackage.java#L134). | Shreyali |
| 7 | `super` | [TravelPackage.java:99](src/shreyali/TravelPackage.java#L99) | `super(name, destination, ...)` calls the parent class's constructor. | Shreyali |
| 8 | Method overriding | [TravelPackage.java:70](src/shreyali/TravelPackage.java#L70), then [line 103](src/shreyali/TravelPackage.java#L103) | The parent's `calculatePrice()`, then the child's `@Override` version. Standard adds 25% ([line 124](src/shreyali/TravelPackage.java#L124)), Luxury adds 50% ([line 145](src/shreyali/TravelPackage.java#L145)). | Shreyali |
| 9 | Runtime polymorphism | [BookingManager.java:123](src/siddhi/BookingManager.java#L123) | `travelPackage.calculatePrice()` is called on a `TravelPackage` variable, and Java runs the Budget, Standard or Luxury version. | Siddhi |
| 9b | Parent reference, child object | [PackageManager.java:115](src/shreyali/PackageManager.java#L115) | `TravelPackage travelPackage;` then `= new BudgetPackage(...)`, `new LuxuryPackage(...)` or `new StandardPackage(...)`. | Shreyali |
| 10 | Method overloading | [BookingManager.java:184](src/siddhi/BookingManager.java#L184) and [line 194](src/siddhi/BookingManager.java#L194) | `search(String bookingId)` and `search(Customer customer)`: same name, different parameters. | Siddhi |
| 10b | Method overloading | [PackageManager.java:181](src/shreyali/PackageManager.java#L181) and [line 195](src/shreyali/PackageManager.java#L195) | `searchPackages(String)` and `searchPackages(double)`. | Shreyali |
| 10c | Method overloading | [TripCustomization.java:61](src/shubhasmita/TripCustomization.java#L61) and [line 80](src/shubhasmita/TripCustomization.java#L80) | `calculateExtraCost()` and `calculateExtraCost(int days)`. | Shubhasmita |
| 11 | Abstraction | [BookingManager.java:168](src/siddhi/BookingManager.java#L168) | Other classes just call `createBooking(...)`. The checking, numbering and saving are hidden inside. See the note below the tables. | Siddhi |
| 12 | Interface | [Destination.java:5](src/shreyali/Destination.java#L5) | `implements Serializable`, so destinations can be saved to a file. | Shreyali |
| 12b | Interface (our own class) | [CustomerPanel.java:1164](src/siddhi/CustomerPanel.java#L1164) | `GlyphIcon implements Icon` and writes all of `Icon`'s methods. | Siddhi |
| 13 | Composition (has-a) | [Main.java:55](src/Main.java#L55) | `Main` has a `PackageManager`, a `BookingManager` and a `CustomerPanel`. Also: `AdminPanel` has an `Admin` ([AdminPanel.java:25](src/shubhasmita/AdminPanel.java#L25)). | Siddhi |
| 14 | Access modifiers | [Booking.java:169](src/siddhi/Booking.java#L169) | `setStatus()` has no `public`, so only classes in the `siddhi` package can call it. | Siddhi |
| 15 | Static variable | [Booking.java:34](src/siddhi/Booking.java#L34) | `nextNumber` is shared by all bookings, so each one gets the next ID: TN1001, TN1002 and so on. | Siddhi |
| 16 | `static final` constants | [TripCustomization.java:19](src/shubhasmita/TripCustomization.java#L19) | Fixed prices such as `STANDARD_HOTEL_PER_NIGHT`. Also `GST_RATE` at [Booking.java:27](src/siddhi/Booking.java#L27). | Shubhasmita |
| 17 | Static method | [Booking.java:145](src/siddhi/Booking.java#L145) | `rupees()` is called as `Booking.rupees(...)` without creating an object. | Siddhi |
| 18 | Enum | [Booking.java:22](src/siddhi/Booking.java#L22) | `Status { CONFIRMED, COMPLETED, CANCELLED }`. Also `HotelCategory` and `TransportType` at [TripCustomization.java:6](src/shubhasmita/TripCustomization.java#L6). | Siddhi |
| 19 | Nested class | [BookingManager.java:33](src/siddhi/BookingManager.java#L33) | `BookingException` is a `static` class inside `BookingManager`. Also `PackageData` at [PackageManager.java:350](src/shreyali/PackageManager.java#L350). | Siddhi |
| 20 | Anonymous class | [DestinationPanel.java:244](src/shreyali/DestinationPanel.java#L244) | A `JPanel` with no class name that overrides `paintComponent()` to draw the picture. Also [CustomerPanel.java:140](src/siddhi/CustomerPanel.java#L140) (`isCellEditable`). | Shreyali |

#### Other Java concepts

| # | Concept | Open this file | What to show there | Whose file |
|---|---|---|---|---|
| 21 | Custom exception | [BookingManager.java:33](src/siddhi/BookingManager.java#L33) | `BookingException extends Exception`. It's thrown at [line 163](src/siddhi/BookingManager.java#L163) when the travel date isn't after today. | Siddhi |
| 22 | `try` / `catch` | [CustomerPanel.java:668](src/siddhi/CustomerPanel.java#L668) | `confirmBooking()` catches `DateTimeParseException` ([line 673](src/siddhi/CustomerPanel.java#L673)) when the date is typed wrongly. | Siddhi |
| 23 | Multi-catch | [AdminPanel.java:187](src/shubhasmita/AdminPanel.java#L187) | `catch (IllegalArgumentException \| IllegalStateException ex)`. Also [PackageManager.java:253](src/shreyali/PackageManager.java#L253). | Shubhasmita |
| 24 | try-with-resources | [BookingManager.java:300](src/siddhi/BookingManager.java#L300) | `try (BufferedWriter writer = ...)` closes the file automatically. | Siddhi |
| 25 | Collections and generics | [BookingManager.java:46](src/siddhi/BookingManager.java#L46) | `ArrayList<Customer>` and `ArrayList<Booking>`. Also `DefaultListModel<Destination>` at [AdminPanel.java:31](src/shubhasmita/AdminPanel.java#L31). | Siddhi |
| 26 | File handling (text) | [BookingManager.java:300](src/siddhi/BookingManager.java#L300) and [line 316](src/siddhi/BookingManager.java#L316) | `BufferedWriter` saves `data/bookings.txt`. `BufferedReader` reads it back. | Siddhi |
| 27 | File handling (objects) | [PackageManager.java:224](src/shreyali/PackageManager.java#L224) and [line 238](src/shreyali/PackageManager.java#L238) | `ObjectOutputStream` saves `data/packages.dat`. `ObjectInputStream` loads it. | Shreyali |
| 28 | Multithreading | [CustomerPanel.java:691](src/siddhi/CustomerPanel.java#L691) | `new Thread(...)`, then `Thread.sleep(2000)` for the fake payment, then `SwingUtilities.invokeLater(...)` to update the screen. | Siddhi |
| 29 | Event handling | [CustomizationPanel.java:79](src/shubhasmita/CustomizationPanel.java#L79) | `addActionListener` on radio buttons and check boxes. `addChangeListener` on the number boxes ([line 81](src/shubhasmita/CustomizationPanel.java#L81)). | Shubhasmita |
| 30 | Arrays (and polymorphism) | [CustomizationPanel.java:74](src/shubhasmita/CustomizationPanel.java#L74) | A `JToggleButton[]` array holds both radio buttons and check boxes, because both are `JToggleButton`s. | Shubhasmita |

> **Note on abstraction:** there is no `abstract` class in the project. If the viva asks for one, `TravelPackage` is the natural choice: the app only ever creates its three subclasses, so it could be marked `abstract` without changing anything else.

### Siddhi: `src/siddhi/` and `src/Main.java`

**`Customer.java`**
- **Encapsulation:** `private` name, email, phone and password. There's no `getPassword()`, only `checkPassword()`.
- **Constructor and `this`:** `this.name = name;` and the other fields.
- **Static method:** `fromFileLine()` builds a `Customer` from one line of the file.
- **Overriding:** `toString()`.

**`Booking.java`**
- **Objects as parameters:** the constructor takes a `Customer`, a `TravelPackage` and a `TripCustomization`.
- **Constructor overloading:** a public constructor for new bookings, and a private `Booking(String[] parts)` for bookings loaded from the file.
- **Enum:** `Status` with CONFIRMED, COMPLETED and CANCELLED.
- **Static members:** `nextNumber` gives IDs TN1001, TN1002 and so on. `GST_RATE`, `DATE_FORMAT`, `rupees()` and `describeChoices()` are static too.
- **Encapsulation and access modifiers:** `setStatus()` has no `public`, so only `BookingManager` (same package) can change a status, and every change gets saved.
- **Overriding:** `toString()`.

**`BookingManager.java`**
- **Custom exception and inheritance:** `BookingException extends Exception`, a nested `static` class.
- **Exception handling:** `throw new BookingException(...)` for bad input. Methods declare `throws BookingException`. An `IOException` is caught and passed on as a `BookingException`.
- **Method overloading:** `search(String bookingId)` and `search(Customer customer)`.
- **Polymorphism:** `calculatePackageCost()` calls `travelPackage.calculatePrice()`.
- **ArrayList and generics:** `ArrayList<Customer>` and `ArrayList<Booking>`.
- **File handling:** `writeLines()` with `BufferedWriter` / `FileWriter` and `readLines()` with `BufferedReader` / `FileReader`, both in try-with-resources.
- **Encapsulation:** `getAllBookings()` returns a copy of the list, so other classes can't change the real one.

**`CustomerPanel.java`**
- **Inheritance:** `CustomerPanel extends JPanel`. `FitWidthPanel extends JPanel`.
- **Interfaces:** `GlyphIcon implements Icon`, and `FitWidthPanel implements Scrollable`.
- **Anonymous classes and overriding:**
  - a `DefaultTableModel` that overrides `isCellEditable()`
  - a table renderer that overrides `getTableCellRendererComponent()` to colour the Status column
  - a `JLabel` that overrides `paintComponent()` to draw circles
  - `MouseAdapter`s that override `mouseEntered()` and `mouseExited()`
- **Method overloading:** `createButton(String, boolean)` and `createButton(String, boolean, char)`.
- **Multithreading:** `confirmBooking()` (see the summary).
- **Exception handling:** `DateTimeParseException` for a badly typed date, and `BookingException` for invalid bookings.
- **Event handling:** `ActionListener`s on every button.

**`Main.java`**
- **Composition (has-a):** `Main` has a `PackageManager`, a `BookingManager` and a `CustomerPanel`, and connects all the panels.
- **Collections:** `HashMap<String, JComponent>` for open pages and `HashMap<String, JButton>` for sidebar links.
- **Method references:** `this::onPackageChosen` is passed to `DestinationPanel` so it can call back into `Main`.
- **Event handling:** an anonymous `MouseAdapter` for the sidebar hover effect.

### Shreyali: `src/shreyali/`

**`Destination.java`**
- **Encapsulation:** `private` fields with getters and setters.
- **Constructor and `this`:** one constructor sets all five fields.
- **Interface:** `implements Serializable`, so destinations can be saved to a file.
- **Overriding:** `toString()`.

**`TravelPackage.java`**
- **Inheritance:** `BudgetPackage`, `StandardPackage` and `LuxuryPackage` extend `TravelPackage`, and each constructor calls `super(...)`.
- **Method overriding:** each subclass overrides `calculatePrice()` (Budget: base price, Standard: +25%, Luxury: +50%) and `getType()`.
- **Polymorphism:** `getPrice()` calls `calculatePrice()`, which runs the subclass's version.
- **Encapsulation:** `private` fields with getters and setters.
- **Interface:** `implements Serializable`.

**`PackageManager.java`**
- **Method overloading:** `addPackage(TravelPackage)` and `addPackage(String type, ...)`, `searchPackages(String)` and `searchPackages(double)`, `removePackage(String)` and `removePackage(String, String)`.
- **Polymorphism:** `addPackage(String type, ...)` creates a `BudgetPackage`, `StandardPackage` or `LuxuryPackage` and stores it in a `TravelPackage` variable.
- **ArrayList and generics:** `ArrayList<Destination>` and `ArrayList<TravelPackage>`.
- **File handling:** `saveToFile()` with `ObjectOutputStream`, and `loadFromFile()` with `ObjectInputStream`.
- **Exception handling:** throws `IllegalArgumentException` for bad input. Uses a multi-catch for `IOException | ClassNotFoundException`.
- **Nested class:** `PackageData implements Serializable`.

**`DestinationPanel.java`**
- **Inheritance:** `extends JPanel`.
- **Constructor overloading:** `DestinationPanel(PackageManager)` calls `this(packageManager, null)`.
- **Anonymous class and overriding:** `createPicture()` overrides `paintComponent()` to draw the destination's picture.
- **Polymorphism:** each package card calls `calculatePrice()` and `getType()`, and the subclass's version runs.
- **Event handling:** clicking a destination card, and the "Choose this package" button.
- **Static method:** `createPicture()` is also used by Siddhi's dashboard.

### Shubhasmita: `src/shubhasmita/`

**`TripCustomization.java`**
- **Enums:** `HotelCategory` (BUDGET, STANDARD, LUXURY) and `TransportType` (BUS, TRAIN, FLIGHT).
- **Static members:** price constants such as `STANDARD_HOTEL_PER_NIGHT` and `FLIGHT_FARE`.
- **Constructor overloading:** `TripCustomization()` calls `this(HotelCategory.BUDGET, TransportType.BUS, 1, 1)`.
- **Method overloading:** `calculateExtraCost()` and `calculateExtraCost(int days)`.
- **Encapsulation:** `setTravellers()` and `setDays()` never allow a value below 1.
- **Interface:** `implements Serializable`.

**`Admin.java`**
- **Encapsulation:** `private` username and password, with getters and setters.
- **Constructor and `this`:** sets the username and password.
- **Conditions:** `validateLogin()` checks both values. `AdminPanel` then uses `if` / `else` on the result.

**`CustomizationPanel.java`**
- **Inheritance:** `extends JPanel`.
- **Polymorphism:** radio buttons and check boxes are kept in one `JToggleButton[]` array (their shared parent class), and all get the same listener.
- **Enums:** each radio button sets a `HotelCategory` or `TransportType` value.
- **Event handling:** `ActionListener` for radio buttons and check boxes, and `ChangeListener` for the travellers and days boxes.
- **Object interaction:** one `TripCustomization` object holds all the choices.

**`AdminPanel.java`**
- **Inheritance:** `extends JPanel`.
- **Constructor overloading:** `AdminPanel()` calls `this(new PackageManager(), new BookingManager())`.
- **Composition and object interaction:** it uses `Admin` for the login, Shreyali's `PackageManager` and Siddhi's `BookingManager`.
- **Exception handling:**
  - a multi-catch for `IllegalArgumentException | IllegalStateException`
  - `NumberFormatException` when the price or days aren't numbers
  - `BookingManager.BookingException` when a status update fails
- **Generics:** `DefaultListModel<Destination>`, `JList<TravelPackage>` and `JComboBox<Booking.Status>`.
- **Event handling:** every Add, Update, Remove and View bill button.

## 7. Team and modules

Each person works only in their own folder. The README in each folder lists what to build in each file.

| Member | Module | Folder |
|---|---|---|
| **Siddhi** (integration lead) | Customer login, booking, billing and My Bookings, plus `Main.java` | [src/siddhi](src/siddhi/README.md) |
| **Shubhasmita** | Trip customization and admin section | [src/shubhasmita](src/shubhasmita/README.md) |
| **Shreyali** | Destinations and travel packages | [src/shreyali](src/shreyali/README.md) |

### Project structure

```
TripNest/
├── README.md
├── .gitignore
├── src/
│   ├── Main.java                 (starts the app; Siddhi)
│   ├── siddhi/
│   │   ├── Customer.java
│   │   ├── Booking.java
│   │   ├── BookingManager.java
│   │   └── CustomerPanel.java
│   ├── shubhasmita/
│   │   ├── TripCustomization.java
│   │   ├── Admin.java
│   │   ├── CustomizationPanel.java
│   │   └── AdminPanel.java
│   └── shreyali/
│       ├── Destination.java
│       ├── TravelPackage.java
│       ├── PackageManager.java
│       └── DestinationPanel.java
├── resources/                    (destination images and icons)
└── data/                         (saved booking and package records)
```

### How we work together

1. Edit only the files in your own folder.
2. The first line of each file is its package name, for example `package shreyali;`
3. Push to GitHub once your file compiles.
4. Siddhi brings all the modules together in `Main.java` and tests the full app.

## 8. How to run

From the project's main folder, in the VS Code terminal:

```
javac --release 21 -d out src/Main.java src/siddhi/*.java src/shubhasmita/*.java src/shreyali/*.java
java -cp out Main
```

You can also open `src/Main.java` in VS Code and click **Run** above the `main` method.

## 9. Final outcome

By the end of the project, we will have a working Java Swing desktop app with:
- a login and registration screen
- a customer dashboard
- destination and travel package browsing
- trip customization
- automatic price calculation
- booking confirmation and a bill
- booking history
- an admin dashboard
- saved records that are still there after the app is closed

**The main idea:** TripNest lets a customer plan a holiday from choosing a destination to confirming the booking, all in one app, while the admin manages the packages and bookings.
