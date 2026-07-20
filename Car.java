/**
 * Abstract base class representing a rentable vehicle.
 * Car and Bike extend this class, demonstrating inheritance & polymorphism.
 */
public abstract class Vehicle {
    private int id;
    private String make;
    private String model;
    private String regNumber;
    private double ratePerDay;
    private boolean available;

    public Vehicle(int id, String make, String model, String regNumber, double ratePerDay, boolean available) {
        this.id = id;
        this.make = make;
        this.model = model;
        this.regNumber = regNumber;
        this.ratePerDay = ratePerDay;
        this.available = available;
    }

    public int getId() { return id; }
    public String getMake() { return make; }
    public String getModel() { return model; }
    public String getRegNumber() { return regNumber; }
    public double getRatePerDay() { return ratePerDay; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    public abstract String getType();
    public abstract String getExtraDetails();

    public String displaySummary() {
        return String.format("[%d] %s %s %s | Reg: %s | Rate: %.2f/day | %s | %s",
                id, getType(), make, model, regNumber, ratePerDay,
                available ? "AVAILABLE" : "RENTED", getExtraDetails());
    }
}
