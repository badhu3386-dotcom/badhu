public class Car extends Vehicle {
    private int seats;

    public Car(int id, String make, String model, String regNumber, double ratePerDay, boolean available, int seats) {
        super(id, make, model, regNumber, ratePerDay, available);
        this.seats = seats;
    }

    public int getSeats() { return seats; }

    @Override
    public String getType() {
        return "CAR";
    }

    @Override
    public String getExtraDetails() {
        return "Seats: " + seats;
    }
}
