public class Bike extends Vehicle {
    private boolean hasPedals;
    private double hourlyRate;

    public Bike(String brand, String model, int year, boolean hasPedals, double hourlyRate) {
        super(brand, model, year);
        this.hasPedals = hasPedals;
        this.hourlyRate = hourlyRate;
    }

    public boolean isHasPedals() { return hasPedals; }
    public void setHasPedals(boolean hasPedals) { this.hasPedals = hasPedals; }
    public double getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(double hourlyRate) { this.hourlyRate = hourlyRate; }

    @Override
    public double calculateRentalCost(int days) {
        return hourlyRate * 8 * days;
    }

    @Override
    protected String getVehicleType() {
        return "Bike";
    }

    @Override
    protected String getSpecificInfo() {
        return (hasPedals ? "1" : "0") + ";" + hourlyRate;
    }
}
