public class Car extends Vehicle {
    private int numberOfDoors;
    private double dailyRate;

    public Car(String brand, String model, int year, int numberOfDoors, double dailyRate) {
        super(brand, model, year);
        this.numberOfDoors = numberOfDoors;
        this.dailyRate = dailyRate;
    }

    public int getNumberOfDoors() { return numberOfDoors; }
    public void setNumberOfDoors(int numberOfDoors) { this.numberOfDoors = numberOfDoors; }
    public double getDailyRate() { return dailyRate; }
    public void setDailyRate(double dailyRate) { this.dailyRate = dailyRate; }

    @Override
    public double calculateRentalCost(int days) {
        return dailyRate * days;
    }

    @Override
    protected String getVehicleType() {
        return "Car";
    }

    @Override
    protected String getSpecificInfo() {
        return numberOfDoors + ";" + dailyRate;
    }
}
