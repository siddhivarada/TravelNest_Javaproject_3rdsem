# Shreyali: Destination and Travel Package Module

You build the destinations and travel packages in TripNest, and the screen where customers browse them and choose a package.

The main [README](../../README.md) explains the whole project.

## Before you start

- Only edit files in `src/shreyali/`.
- The first line of every file in this folder must be `package shreyali;`
- Push to GitHub once a file compiles.
- Siddhi will add your panel to the main window in `Main.java`.

## Files

| File | What to build | Concepts to use |
|---|---|---|
| `Destination.java` | Store a destination's name, location, description, category and image. | Classes, objects, encapsulation, constructors |
| `TravelPackage.java` | Store package details: name, destination, price, number of days and what's included. Each package type (Budget, Standard, Luxury) calculates its price differently. | Classes, constructors, inheritance, method overriding, polymorphism |
| `PackageManager.java` | Add, update, remove, search for and get destinations and packages. Save them to a file. | ArrayList, loops, methods, generics, file handling |
| `DestinationPanel.java` | A screen for browsing destinations, seeing each one's packages and choosing a package. | Swing, inheritance, event handling, object interaction |

## Sample data to start with

Destinations: Goa, Manali, Kerala

| Package | Duration | Starting price |
|---|---|---|
| Budget Goa Trip | 3 days | ₹5,000 |
| Standard Goa Trip | 4 days | ₹8,000 |
| Luxury Goa Trip | 5 days | ₹15,000 |

## Tips for each file

**Destination.java**
- Make the fields `private` and use getters and setters to access them.
- Write a constructor that fills in all the fields.
- Store the image as a file path in the `resources/` folder, for example `"resources/goa.jpg"`.

**TravelPackage.java**
- `TravelPackage` is the parent class. It has a method like `calculatePrice()`.
- Add three subclasses in the same file, `BudgetPackage`, `StandardPackage` and `LuxuryPackage`, that each **override** `calculatePrice()`.
- Override `toString()` so a package prints nicely.
- Other folders only use the `TravelPackage` type. Calling `calculatePrice()` on it runs the right subclass's version, which is the polymorphism.

**PackageManager.java**
- Keep lists as `ArrayList<Destination>` and `ArrayList<TravelPackage>`. The `<...>` part is generics.
- Use loops to search, for example by destination or by maximum price.
- Add a method like `addPackage(String type, ...)` that creates the right subclass. The subclasses aren't `public`, so the admin screen needs this method to create them.
- Save and load packages and destinations from a file in the `data/` folder, so packages the admin adds are still there next time.

**DestinationPanel.java**
- `extends JPanel`
- Show the destinations with their image and short description.
- Clicking a destination shows its packages from `PackageManager`.
- The customer chooses a package here.

## Works with

- Siddhi's `Booking` uses your `TravelPackage`, so keep its getters `public`.
- Shubhasmita's `AdminPanel` uses your `PackageManager` to add, update and remove destinations and packages.

### Methods Siddhi's code calls

Siddhi's booking code already calls these methods on `TravelPackage`. Please use exactly these names, or the project won't compile:

| Method | What it returns |
|---|---|
| `public String getName()` | The package name, for example `"Standard Goa Trip"` |
| `public double calculatePrice()` | The price for **one person**. Each subclass overrides it. |

The booking code multiplies `calculatePrice()` by the number of travellers, so don't include travellers in it.
