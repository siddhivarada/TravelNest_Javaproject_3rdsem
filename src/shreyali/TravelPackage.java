
package shreyali;

import java.io.Serializable;

public class TravelPackage implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;
    private Destination destination;
    private double basePrice;
    private int days;
    private String inclusions;

    public TravelPackage(String name, Destination destination,
            double basePrice, int days, String inclusions) {

        this.name = name;
        this.destination = destination;
        this.basePrice = basePrice;
        this.days = days;
        this.inclusions = inclusions;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Destination getDestination() {
        return destination;
    }

    public void setDestination(Destination destination) {
        this.destination = destination;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public void setPrice(double basePrice) {
        this.basePrice = basePrice;
    }

    public double getPrice() {
        return calculatePrice();
    }

    public int getDays() {
        return days;
    }

    public void setDays(int days) {
        this.days = days;
    }

    public String getInclusions() {
        return inclusions;
    }

    public void setInclusions(String inclusions) {
        this.inclusions = inclusions;
    }

    public double calculatePrice() {
        return basePrice;
    }

    public String getType() {
        return "Standard";
    }

    @Override
    public String toString() {

        String destinationName = (destination == null)
                ? "No destination"
                : destination.getName();

        return name + " (" + days + " days) - ₹"
                + String.format("%.2f", calculatePrice())
                + " | " + destinationName
                + " | Includes: " + inclusions;
    }
}

class BudgetPackage extends TravelPackage {

    private static final long serialVersionUID = 1L;

    public BudgetPackage(String name, Destination destination,
            double basePrice, int days, String inclusions) {

        super(name, destination, basePrice, days, inclusions);
    }

    @Override
    public double calculatePrice() {
        return getBasePrice();
    }

    @Override
    public String getType() {
        return "Budget";
    }
}

class StandardPackage extends TravelPackage {

    private static final long serialVersionUID = 1L;

    public StandardPackage(String name, Destination destination,
            double basePrice, int days, String inclusions) {

        super(name, destination, basePrice, days, inclusions);
    }

    @Override
    public double calculatePrice() {
        return getBasePrice() * 1.25;
    }

    @Override
    public String getType() {
        return "Standard";
    }
}

class LuxuryPackage extends TravelPackage {

    private static final long serialVersionUID = 1L;

    public LuxuryPackage(String name, Destination destination,
            double basePrice, int days, String inclusions) {

        super(name, destination, basePrice, days, inclusions);
    }

    @Override
    public double calculatePrice() {
        return getBasePrice() * 1.5;
    }

    @Override
    public String getType() {
        return "Luxury";
    }
}
