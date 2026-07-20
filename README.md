import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles all database connectivity and CRUD operations using JDBC + SQLite.
 * Keeping all SQL in one class keeps the rest of the app clean (separation of concerns).
 */
public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:rental.db";
    private Connection connection;

    public DatabaseManager() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            createTables();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to connect to database: " + e.getMessage(), e);
        }
    }

    private void createTables() throws SQLException {
        String vehicles = "CREATE TABLE IF NOT EXISTS vehicles (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "type TEXT NOT NULL," +
                "make TEXT NOT NULL," +
                "model TEXT NOT NULL," +
                "reg_number TEXT UNIQUE NOT NULL," +
                "rate_per_day REAL NOT NULL," +
                "available INTEGER NOT NULL DEFAULT 1," +
                "seats INTEGER," +
                "has_gear INTEGER" +
                ");";

        String customers = "CREATE TABLE IF NOT EXISTS customers (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "phone TEXT," +
                "license_number TEXT" +
                ");";

        String rentals = "CREATE TABLE IF NOT EXISTS rentals (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "vehicle_id INTEGER NOT NULL," +
                "customer_id INTEGER NOT NULL," +
                "rent_date TEXT NOT NULL," +
                "return_date TEXT," +
                "total_cost REAL DEFAULT 0," +
                "status TEXT NOT NULL," +
                "FOREIGN KEY (vehicle_id) REFERENCES vehicles(id)," +
                "FOREIGN KEY (customer_id) REFERENCES customers(id)" +
                ");";

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(vehicles);
            stmt.execute(customers);
            stmt.execute(rentals);
        }
    }

    // ---------- VEHICLE OPERATIONS ----------

    public void addVehicle(Vehicle v) throws SQLException {
        String sql = "INSERT INTO vehicles (type, make, model, reg_number, rate_per_day, available, seats, has_gear) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, v.getType());
            ps.setString(2, v.getMake());
            ps.setString(3, v.getModel());
            ps.setString(4, v.getRegNumber());
            ps.setDouble(5, v.getRatePerDay());
            ps.setInt(6, v.isAvailable() ? 1 : 0);

            if (v instanceof Car) {
                Car car = (Car) v;
                ps.setInt(7, car.getSeats());
                ps.setNull(8, Types.INTEGER);
            } else if (v instanceof Bike) {
                Bike bike = (Bike) v;
                ps.setNull(7, Types.INTEGER);
                ps.setInt(8, bike.hasGear() ? 1 : 0);
            }
            ps.executeUpdate();
        }
    }

    private Vehicle mapRowToVehicle(ResultSet rs) throws SQLException {
        String type = rs.getString("type");
        int id = rs.getInt("id");
        String make = rs.getString("make");
        String model = rs.getString("model");
        String reg = rs.getString("reg_number");
        double rate = rs.getDouble("rate_per_day");
        boolean available = rs.getInt("available") == 1;

        if (type.equals("CAR")) {
            int seats = rs.getInt("seats");
            return new Car(id, make, model, reg, rate, available, seats);
        } else {
            boolean hasGear = rs.getInt("has_gear") == 1;
            return new Bike(id, make, model, reg, rate, available, hasGear);
        }
    }

    public List<Vehicle> getAllVehicles() throws SQLException {
        List<Vehicle> list = new ArrayList<>();
        String sql = "SELECT * FROM vehicles ORDER BY id";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRowToVehicle(rs));
            }
        }
        return list;
    }

    public List<Vehicle> getAvailableVehicles() throws SQLException {
        List<Vehicle> list = new ArrayList<>();
        String sql = "SELECT * FROM vehicles WHERE available = 1 ORDER BY id";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRowToVehicle(rs));
            }
        }
        return list;
    }

    public Vehicle getVehicleById(int id) throws SQLException {
        String sql = "SELECT * FROM vehicles WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRowToVehicle(rs);
            }
        }
        return null;
    }

    public void setVehicleAvailability(int vehicleId, boolean available) throws SQLException {
        String sql = "UPDATE vehicles SET available = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, available ? 1 : 0);
            ps.setInt(2, vehicleId);
            ps.executeUpdate();
        }
    }

    // ---------- CUSTOMER OPERATIONS ----------

    public int addCustomer(Customer c) throws SQLException {
        String sql = "INSERT INTO customers (name, phone, license_number) VALUES (?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getName());
            ps.setString(2, c.getPhone());
            ps.setString(3, c.getLicenseNumber());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    public List<Customer> getAllCustomers() throws SQLException {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT * FROM customers ORDER BY id";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Customer(rs.getInt("id"), rs.getString("name"),
                        rs.getString("phone"), rs.getString("license_number")));
            }
        }
        return list;
    }

    public Customer getCustomerById(int id) throws SQLException {
        String sql = "SELECT * FROM customers WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Customer(rs.getInt("id"), rs.getString("name"),
                            rs.getString("phone"), rs.getString("license_number"));
                }
            }
        }
        return null;
    }

    // ---------- RENTAL OPERATIONS ----------

    public int createRental(int vehicleId, int customerId, String rentDate) throws SQLException {
        String sql = "INSERT INTO rentals (vehicle_id, customer_id, rent_date, status) VALUES (?, ?, ?, 'ACTIVE')";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, vehicleId);
            ps.setInt(2, customerId);
            ps.setString(3, rentDate);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    public void completeRental(int rentalId, String returnDate, double totalCost) throws SQLException {
        String sql = "UPDATE rentals SET return_date = ?, total_cost = ?, status = 'RETURNED' WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, returnDate);
            ps.setDouble(2, totalCost);
            ps.setInt(3, rentalId);
            ps.executeUpdate();
        }
    }

    public List<Rental> getActiveRentals() throws SQLException {
        return getRentalsByStatus("ACTIVE");
    }

    public List<Rental> getAllRentals() throws SQLException {
        List<Rental> list = new ArrayList<>();
        String sql = "SELECT * FROM rentals ORDER BY id";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRowToRental(rs));
        }
        return list;
    }

    private List<Rental> getRentalsByStatus(String status) throws SQLException {
        List<Rental> list = new ArrayList<>();
        String sql = "SELECT * FROM rentals WHERE status = ? ORDER BY id";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRowToRental(rs));
            }
        }
        return list;
    }

    public Rental getRentalById(int id) throws SQLException {
        String sql = "SELECT * FROM rentals WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRowToRental(rs);
            }
        }
        return null;
    }

    private Rental mapRowToRental(ResultSet rs) throws SQLException {
        return new Rental(
                rs.getInt("id"),
                rs.getInt("vehicle_id"),
                rs.getInt("customer_id"),
                rs.getString("rent_date"),
                rs.getString("return_date"),
                rs.getDouble("total_cost"),
                rs.getString("status")
        );
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) connection.close();
        } catch (SQLException e) {
            System.err.println("Error closing database connection: " + e.getMessage());
        }
    }
}
