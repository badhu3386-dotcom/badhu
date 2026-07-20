public class Customer {
    private int id;
    private String name;
    private String phone;
    private String licenseNumber;

    public Customer(int id, String name, String phone, String licenseNumber) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.licenseNumber = licenseNumber;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getLicenseNumber() { return licenseNumber; }

    public String displaySummary() {
        return String.format("[%d] %s | Phone: %s | License: %s", id, name, phone, licenseNumber);
    }
}
