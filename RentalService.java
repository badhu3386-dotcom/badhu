public class Rental {
    private int id;
    private int vehicleId;
    private int customerId;
    private String rentDate;
    private String returnDate;
    private double totalCost;
    private String status;

    public Rental(int id, int vehicleId, int customerId, String rentDate,
                  String returnDate, double totalCost, String status) {
        this.id = id;
        this.vehicleId = vehicleId;
        this.customerId = customerId;
        this.rentDate = rentDate;
        this.returnDate = returnDate;
        this.totalCost = totalCost;
        this.status = status;
    }

    public int getId() { return id; }
    public int getVehicleId() { return vehicleId; }
    public int getCustomerId() { return customerId; }
    public String getRentDate() { return rentDate; }
    public String getReturnDate() { return returnDate; }
    public double getTotalCost() { return totalCost; }
    public String getStatus() { return status; }

    public String displaySummary() {
        return String.format("Rental[%d] VehicleID:%d CustomerID:%d | Rented: %s | Returned: %s | Cost: %.2f | %s",
                id, vehicleId, customerId, rentDate,
                (returnDate == null || returnDate.isEmpty()) ? "-" : returnDate,
                totalCost, status);
    }
}
