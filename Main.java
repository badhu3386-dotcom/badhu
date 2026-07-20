import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Business logic layer sitting between Main (UI) and DatabaseManager (persistence).
 */
public class RentalService {
    private final DatabaseManager db;
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ISO_LOCAL_DATE;

    public RentalService(DatabaseManager db) {
        this.db = db;
    }

    public void addCar(String make, String model, String reg, double rate, int seats) throws SQLException {
        Vehicle car = new Car(0, make, model, reg, rate, true, seats);
        db.addVehicle(car);
    }

    public void addBike(String make, String model, String reg, double rate, boolean hasGear) throws SQLException {
        Vehicle bike = new Bike(0, make, model, reg, rate, true, hasGear);
        db.addVehicle(bike);
    }

    public List<Vehicle> listAvailableVehicles() throws SQLException {
        return db.getAvailableVehicles();
    }

    public List<Vehicle> listAllVehicles() throws SQLException {
        return db.getAllVehicles();
    }

    public int registerCustomer(String name, String phone, String license) throws SQLException {
        return db.addCustomer(new Customer(0, name, phone, license));
    }

    public List<Customer> listCustomers() throws SQLException {
        return db.getAllCustomers();
    }

    public int rentVehicle(int vehicleId, int customerId) throws SQLException {
        Vehicle v = db.getVehicleById(vehicleId);
        if (v == null || !v.isAvailable()) {
            return -1;
        }
        String today = LocalDate.now().format(DATE_FMT);
        int rentalId = db.createRental(vehicleId, customerId, today);
        db.setVehicleAvailability(vehicleId, false);
        return rentalId;
    }

    public double returnVehicle(int rentalId) throws SQLException {
        Rental rental = db.getRentalById(rentalId);
        if (rental == null || !rental.getStatus().equals("ACTIVE")) {
            return -1;
        }
        Vehicle v = db.getVehicleById(rental.getVehicleId());
        LocalDate rentDate = LocalDate.parse(rental.getRentDate(), DATE_FMT);
        LocalDate returnDate = LocalDate.now();
        long days = ChronoUnit.DAYS.between(rentDate, returnDate);
        if (days < 1) days = 1;

        double totalCost = days * v.getRatePerDay();

        db.completeRental(rentalId, returnDate.format(DATE_FMT), totalCost);
        db.setVehicleAvailability(v.getId(), true);
        return totalCost;
    }

    public List<Rental> listActiveRentals() throws SQLException {
        return db.getActiveRentals();
    }

    public List<Rental> listRentalHistory() throws SQLException {
        return db.getAllRentals();
    }

    public Vehicle getVehicle(int id) throws SQLException {
        return db.getVehicleById(id);
    }

    public Customer getCustomer(int id) throws SQLException {
        return db.getCustomerById(id);
    }
}
