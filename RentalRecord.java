import java.time.LocalDate;

public class RentalRecord {
    private final String vehicleId;
    private final String customerId;
    private final LocalDate rentDate;
    private final LocalDate returnDate;
    private final double amountPaid;

    public RentalRecord(String vehicleId, String customerId, LocalDate rentDate) {
        this.vehicleId = vehicleId;
        this.customerId = customerId;
        this.rentDate = rentDate;
        this.returnDate = null;
        this.amountPaid = 0.0;
    }

    public RentalRecord(String vehicleId, String customerId, LocalDate rentDate, LocalDate returnDate, double amountPaid) {
        this.vehicleId = vehicleId;
        this.customerId = customerId;
        this.rentDate = rentDate;
        this.returnDate = returnDate;
        this.amountPaid = amountPaid;
    }

    public String getVehicleId() { return vehicleId; }
    public String getCustomerId() { return customerId; }
    public LocalDate getRentDate() { return rentDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public double getAmountPaid() { return amountPaid; }

    public String toCSV() {
        return String.format("%s,%s,%s,%s,%.2f",
                vehicleId,
                customerId,
                rentDate,
                returnDate == null ? "" : returnDate,
                amountPaid);
    }

    public static RentalRecord fromCSV(String line) {
        String[] parts = line.split(",", -1);
        if (parts.length < 5) return null;
        LocalDate rent = LocalDate.parse(parts[2]);
        LocalDate ret = parts[3].isEmpty() ? null : LocalDate.parse(parts[3]);
        double paid = Double.parseDouble(parts[4]);
        return new RentalRecord(parts[0], parts[1], rent, ret, paid);
    }
}
