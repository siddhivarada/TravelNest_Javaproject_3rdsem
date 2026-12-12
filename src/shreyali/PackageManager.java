
package shreyali;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PackageManager {

    private static final Path DATA_FILE = Paths.get("data", "packages.dat");

    private final ArrayList<Destination> destinations = new ArrayList<>();
    private final ArrayList<TravelPackage> packages = new ArrayList<>();

    public PackageManager() {
        if (Files.exists(DATA_FILE)) {
            loadFromFile();
        } else {
            addSampleData();
        }
    }

    public ArrayList<Destination> getDestinations() {
        return new ArrayList<>(destinations);
    }

    public ArrayList<TravelPackage> getPackages() {
        return new ArrayList<>(packages);
    }

    public void addDestination(Destination destination) {
        requireValue(destination, "Destination");

        if (findDestination(destination.getName()) != null) {
            throw new IllegalArgumentException("Destination already exists.");
        }

        destinations.add(destination);
        saveToFile();
    }

    public void updateDestination(Destination updatedDestination) {
        requireValue(updatedDestination, "Destination");

        Destination existing = findDestination(updatedDestination.getName());

        if (existing == null) {
            throw new IllegalArgumentException("Destination not found.");
        }

        int index = destinations.indexOf(existing);
        destinations.set(index, updatedDestination);

        for (TravelPackage travelPackage : packages) {
            if (travelPackage.getDestination() != null &&
                sameName(travelPackage.getDestination().getName(),
                         updatedDestination.getName())) {
                travelPackage.setDestination(updatedDestination);
            }
        }

        saveToFile();
    }

    public boolean removeDestination(String name) {
        Destination destination = findDestination(name);

        if (destination == null) {
            return false;
        }

        destinations.remove(destination);

        packages.removeIf(travelPackage ->
            travelPackage.getDestination() != null &&
            sameName(travelPackage.getDestination().getName(), name));

        saveToFile();
        return true;
    }

    public void addPackage(TravelPackage travelPackage) {
        requireValue(travelPackage, "Travel package");

        if (travelPackage.getDestination() == null) {
            throw new IllegalArgumentException("Destination is required.");
        }

        if (findDestination(travelPackage.getDestination().getName()) == null) {
            throw new IllegalArgumentException("Add destination first.");
        }

        if (findPackage(travelPackage.getName(),
                travelPackage.getDestination().getName()) != null) {
            throw new IllegalArgumentException("Package already exists.");
        }

        packages.add(travelPackage);
        saveToFile();
    }

    public TravelPackage addPackage(String type, String name,
            Destination destination, double basePrice,
            int days, String inclusions) {

        requireValue(type, "Package type");

        String normalizedType = type.toLowerCase(Locale.ROOT);
        TravelPackage travelPackage;

        if (normalizedType.contains("budget")) {
            travelPackage = new BudgetPackage(
                name, destination, basePrice, days, inclusions);
        } else if (normalizedType.contains("luxury")) {
            travelPackage = new LuxuryPackage(
                name, destination, basePrice, days, inclusions);
        } else if (normalizedType.contains("standard")) {
            travelPackage = new StandardPackage(
                name, destination, basePrice, days, inclusions);
        } else {
            throw new IllegalArgumentException(
                "Package type must be Budget, Standard or Luxury.");
        }

        addPackage(travelPackage);
        return travelPackage;
    }

    public void updatePackage(TravelPackage updatedPackage) {
        requireValue(updatedPackage, "Travel package");

        if (updatedPackage.getDestination() == null) {
            throw new IllegalArgumentException("Destination is required.");
        }

        TravelPackage existing = findPackage(
            updatedPackage.getName(),
            updatedPackage.getDestination().getName());

        if (existing == null) {
            throw new IllegalArgumentException("Package not found.");
        }

        packages.set(packages.indexOf(existing), updatedPackage);
        saveToFile();
    }

    public boolean removePackage(String name) {
        boolean removed = packages.removeIf(
            travelPackage -> sameName(travelPackage.getName(), name));

        if (removed) {
            saveToFile();
        }

        return removed;
    }

    public boolean removePackage(String name, String destinationName) {
        TravelPackage travelPackage = findPackage(name, destinationName);

        if (travelPackage == null) {
            return false;
        }

        packages.remove(travelPackage);
        saveToFile();
        return true;
    }

    public Destination searchDestination(String name) {
        return findDestination(name);
    }

    public ArrayList<TravelPackage> searchPackages(String destinationName) {
        ArrayList<TravelPackage> matches = new ArrayList<>();

        for (TravelPackage travelPackage : packages) {
            if (travelPackage.getDestination() != null &&
                sameName(travelPackage.getDestination().getName(),
                         destinationName)) {
                matches.add(travelPackage);
            }
        }

        return matches;
    }

    public ArrayList<TravelPackage> searchPackages(double maximumPrice) {
        ArrayList<TravelPackage> matches = new ArrayList<>();

        for (TravelPackage travelPackage : packages) {
            if (travelPackage.calculatePrice() <= maximumPrice) {
                matches.add(travelPackage);
            }
        }

        return matches;
    }

    public ArrayList<TravelPackage> getPackagesForDestination(
            Destination destination) {
        if (destination == null) {
            return new ArrayList<>();
        }

        return searchPackages(destination.getName());
    }

    public void saveToFile() {
        try {
            Path parent = DATA_FILE.getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            ObjectOutputStream output = new ObjectOutputStream(
                Files.newOutputStream(DATA_FILE));

            output.writeObject(new PackageData(destinations, packages));
            output.close();

        } catch (IOException exception) {
            throw new IllegalStateException(
                "Could not save destinations and packages.", exception);
        }
    }

    private void loadFromFile() {
        try {
            ObjectInputStream input = new ObjectInputStream(
                Files.newInputStream(DATA_FILE));

            Object storedData = input.readObject();
            input.close();

            if (!(storedData instanceof PackageData)) {
                throw new IOException("Invalid package data format.");
            }

            PackageData data = (PackageData) storedData;

            destinations.addAll(data.destinations);
            packages.addAll(data.packages);

        } catch (IOException | ClassNotFoundException exception) {
            throw new IllegalStateException(
                "Could not load destinations and packages.", exception);
        }
    }

    private void addSampleData() {
        Destination goa = new Destination(
            "Goa", "Goa, India",
            "Beaches, historic sites and lively markets.",
            "Beach", "resources/goa.jpg");

        Destination manali = new Destination(
            "Manali", "Himachal Pradesh, India",
            "Mountain scenery and outdoor adventures.",
            "Mountain", "resources/manali.jpg");

        Destination kerala = new Destination(
            "Kerala", "Kerala, India",
            "Backwaters, beaches and green hills.",
            "Nature", "resources/kerala.jpg");

        destinations.add(goa);
        destinations.add(manali);
        destinations.add(kerala);

        packages.add(new BudgetPackage(
            "Budget Goa Trip", goa, 5000, 3,
            "Accommodation and local travel"));

        packages.add(new StandardPackage(
            "Standard Goa Trip", goa, 6400, 4,
            "Hotel, breakfast and sightseeing"));

        packages.add(new LuxuryPackage(
            "Luxury Goa Trip", goa, 10000, 5,
            "Luxury hotel, meals and activities"));

        packages.add(new BudgetPackage(
            "Budget Manali Trip", manali, 4500, 3,
            "Guest house and local travel"));

        packages.add(new StandardPackage(
            "Standard Manali Trip", manali, 5600, 4,
            "Hotel, breakfast and Solang Valley visit"));

        packages.add(new LuxuryPackage(
            "Luxury Manali Trip", manali, 8000, 5,
            "Resort, all meals and adventure activities"));

        packages.add(new BudgetPackage(
            "Budget Kerala Trip", kerala, 5500, 3,
            "Homestay and local travel"));

        packages.add(new StandardPackage(
            "Standard Kerala Trip", kerala, 7200, 4,
            "Hotel, breakfast and backwater cruise"));

        packages.add(new LuxuryPackage(
            "Luxury Kerala Trip", kerala, 11000, 5,
            "Houseboat stay, all meals and spa"));
    }

    private Destination findDestination(String name) {
        for (Destination destination : destinations) {
            if (sameName(destination.getName(), name)) {
                return destination;
            }
        }

        return null;
    }

    private TravelPackage findPackage(String name, String destinationName) {
        for (TravelPackage travelPackage : packages) {
            if (sameName(travelPackage.getName(), name) &&
                travelPackage.getDestination() != null &&
                sameName(travelPackage.getDestination().getName(),
                         destinationName)) {
                return travelPackage;
            }
        }

        return null;
    }

    private boolean sameName(String first, String second) {
        return first != null && second != null &&
               first.equalsIgnoreCase(second);
    }

    private void requireValue(Object value, String label) {
        if (value == null) {
            throw new IllegalArgumentException(label + " cannot be null.");
        }
    }

    private static class PackageData implements java.io.Serializable {

        private static final long serialVersionUID = 1L;

        private final List<Destination> destinations;
        private final List<TravelPackage> packages;

        private PackageData(List<Destination> destinations,
                            List<TravelPackage> packages) {
            this.destinations = new ArrayList<>(destinations);
            this.packages = new ArrayList<>(packages);
        }
    }
}
