import java.util.UUID;

public abstract class Vehicle {
    private String id;
    private String brand;
    private String model;
    private int year;
    private boolean rented;
    private String rentedByCustomerId;

    public Vehicle(String brand, String model, int year) {
        this.id = "V-" + (int)(Math.random() * 9000 + 1000);
        this.brand = brand;
        this.model = model;
        this.year = year;
        this.rented = false;
        this.rentedByCustomerId = null;
    }

    public String getId() { return id; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public boolean isRented() { return rented; }
    public String getRentedByCustomerId() { return rentedByCustomerId; }

    public void rent(String customerId) {
        this.rented = true;
        this.rentedByCustomerId = customerId;
    }

    public void returnVehicle() {
        this.rented = false;
        this.rentedByCustomerId = null;
    }

    public abstract double calculateRentalCost(int days);

    public String toCSV() {
        return String.format("%s,%s,%s,%d,%s,%s,%b,%s",
                id, brand, model, year, getVehicleType(), getSpecificInfo(), rented,
                rentedByCustomerId == null ? "" : rentedByCustomerId);
    }

    protected abstract String getVehicleType();
    protected abstract String getSpecificInfo();
}
