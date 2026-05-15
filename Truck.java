public class Truck extends Vehicle {
    private int cargoCapacity;
    private double dailyRate;

    public Truck(String brand, String model, int year, int cargoCapacity, double dailyRate) {
        super(brand, model, year);
        this.cargoCapacity = cargoCapacity;
        this.dailyRate = dailyRate;
    }

    public int getCargoCapacity() { return cargoCapacity; }
    public void setCargoCapacity(int cargoCapacity) { this.cargoCapacity = cargoCapacity; }
    public double getDailyRate() { return dailyRate; }
    public void setDailyRate(double dailyRate) { this.dailyRate = dailyRate; }

    @Override
    public double calculateRentalCost(int days) {
        return dailyRate * days;
    }

    @Override
    protected String getVehicleType() {
        return "Truck";
    }

    @Override
    protected String getSpecificInfo() {
        return cargoCapacity + ";" + dailyRate;
    }
}
