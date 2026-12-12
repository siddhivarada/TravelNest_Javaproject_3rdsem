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

## 6. Java concepts and where we use them

We use the concepts from our Java syllabus in the real code. Each of us should be able to explain our own classes and methods in the viva.

| Java concept | Example in TripNest | File(s) |
|---|---|---|
| Classes and objects | Customer, Destination, Booking | `Customer`, `Destination`, `Booking` |
| Constructors | Setting up customer and package objects | `Customer`, `TravelPackage`, `TripCustomization` |
| Encapsulation | Keeping customer and booking details private | `Customer`, `Booking`, `Admin` |
| Inheritance | Different travel package types, and screens that extend `JPanel` | `TravelPackage`, all `*Panel` files |
| Method overriding | Each package type calculates its price differently | `TravelPackage` |
| Polymorphism | Calculating the price through a common `TravelPackage` reference | `TravelPackage`, `BookingManager` |
| Method overloading | Different ways to search and book | `BookingManager`, `TripCustomization` |
| ArrayList and generics | Keeping lists of packages and bookings | `PackageManager`, `BookingManager`, `AdminPanel` |
| Exception handling | Handling invalid or unavailable bookings | `BookingManager` |
| Enums | Booking status and hotel category | `Booking`, `TripCustomization` |
| File handling | Saving and loading records | `BookingManager`, `PackageManager` |
| Multithreading | Simulating booking confirmation in the background | `CustomerPanel` |
| Event handling | Responding to button clicks and choices | all `*Panel` files |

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
