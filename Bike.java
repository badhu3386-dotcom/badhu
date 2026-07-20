import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        DatabaseManager db = new DatabaseManager();
        RentalService service = new RentalService(db);

        boolean running = true;
        while (running) {
            printMenu();
            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> addVehicle(service);
                    case "2" -> viewAvailableVehicles(service);
                    case "3" -> viewAllVehicles(service);
                    case "4" -> addCustomer(service);
                    case "5" -> viewCustomers(service);
                    case "6" -> rentVehicle(service);
                    case "7" -> returnVehicle(service);
                    case "8" -> viewActiveRentals(service);
                    case "9" -> viewRentalHistory(service);
                    case "0" -> {
                        running = false;
                        System.out.println("Goodbye!");
                    }
                    default -> System.out.println("Invalid option, try again.");
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Invalid number entered.");
            }
        }
        db.close();
        sc.close();
    }

    private static void printMenu() {
        System.out.println("""

                ===== VEHICLE RENTAL MANAGEMENT SYSTEM =====
                1. Add Vehicle
                2. View Available Vehicles
                3. View All Vehicles
                4. Register Customer
                5. View Customers
                6. Rent a Vehicle
                7. Return a Vehicle
                8. View Active Rentals
                9. View Rental History
                0. Exit
                =============================================
                Enter choice: """);
    }

    private static void addVehicle(RentalService service) throws SQLException {
        System.out.print("Type (car/bike): ");
        String type = sc.nextLine().trim().toLowerCase();
        System.out.print("Make: ");
        String make = sc.nextLine().trim();
        System.out.print("Model: ");
        String model = sc.nextLine().trim();
        System.out.print("Registration number: ");
        String reg = sc.nextLine().trim();
        System.out.print("Rate per day: ");
        double rate = Double.parseDouble(sc.nextLine().trim());

        if (type.equals("car")) {
            System.out.print("Seats: ");
            int seats = Integer.parseInt(sc.nextLine().trim());
            service.addCar(make, model, reg, rate, seats);
            System.out.println("Car added.");
        } else if (type.equals("bike")) {
            System.out.print("Has gear? (y/n): ");
            boolean hasGear = sc.nextLine().trim().equalsIgnoreCase("y");
            service.addBike(make, model, reg, rate, hasGear);
            System.out.println("Bike added.");
        } else {
            System.out.println("Unknown type. Use 'car' or 'bike'.");
        }
    }

    private static void viewAvailableVehicles(RentalService service) throws SQLException {
        List<Vehicle> vehicles = service.listAvailableVehicles();
        if (vehicles.isEmpty()) {
            System.out.println("No vehicles available right now.");
            return;
        }
        System.out.println("--- Available Vehicles ---");
        for (Vehicle v : vehicles) System.out.println(v.displaySummary());
    }

    private static void viewAllVehicles(RentalService service) throws SQLException {
        List<Vehicle> vehicles = service.listAllVehicles();
        if (vehicles.isEmpty()) {
            System.out.println("No vehicles in the system yet.");
            return;
        }
        System.out.println("--- All Vehicles ---");
        for (Vehicle v : vehicles) System.out.println(v.displaySummary());
    }

    private static void addCustomer(RentalService service) throws SQLException {
        System.out.print("Name: ");
        String name = sc.nextLine().trim();
        System.out.print("Phone: ");
        String phone = sc.nextLine().trim();
        System.out.print("License number: ");
        String license = sc.nextLine().trim();
        int id = service.registerCustomer(name, phone, license);
        System.out.println("Customer registered with ID: " + id);
    }

    private static void viewCustomers(RentalService service) throws SQLException {
        List<Customer> customers = service.listCustomers();
        if (customers.isEmpty()) {
            System.out.println("No customers registered yet.");
            return;
        }
        System.out.println("--- Customers ---");
        for (Customer c : customers) System.out.println(c.displaySummary());
    }

    private static void rentVehicle(RentalService service) throws SQLException {
        viewAvailableVehicles(service);
        System.out.print("Enter Vehicle ID to rent: ");
        int vehicleId = Integer.parseInt(sc.nextLine().trim());
        viewCustomers(service);
        System.out.print("Enter Customer ID: ");
        int customerId = Integer.parseInt(sc.nextLine().trim());

        int rentalId = service.rentVehicle(vehicleId, customerId);
        if (rentalId == -1) {
            System.out.println("Vehicle unavailable or does not exist.");
        } else {
            System.out.println("Rental created successfully. Rental ID: " + rentalId);
        }
    }

    private static void returnVehicle(RentalService service) throws SQLException {
        viewActiveRentals(service);
        System.out.print("Enter Rental ID to return: ");
        int rentalId = Integer.parseInt(sc.nextLine().trim());

        double cost = service.returnVehicle(rentalId);
        if (cost == -1) {
            System.out.println("Rental not found or already returned.");
        } else {
            System.out.printf("Vehicle returned. Total cost: %.2f%n", cost);
        }
    }

    private static void viewActiveRentals(RentalService service) throws SQLException {
        List<Rental> rentals = service.listActiveRentals();
        if (rentals.isEmpty()) {
            System.out.println("No active rentals.");
            return;
        }
        System.out.println("--- Active Rentals ---");
        for (Rental r : rentals) System.out.println(r.displaySummary());
    }

    private static void viewRentalHistory(RentalService service) throws SQLException {
        List<Rental> rentals = service.listRentalHistory();
        if (rentals.isEmpty()) {
            System.out.println("No rental history yet.");
            return;
        }
        System.out.println("--- Rental History ---");
        for (Rental r : rentals) System.out.println(r.displaySummary());
    }
}
