import java.util.*;

public class Customer {
    private final String id;
    private String name;
    private String phone;
    private String email;
    private String address;
    private final List<RentalRecord> rentalHistory = new ArrayList<>();

    public Customer(String name, String phone, String email, String address) {
        this.id = "C-" + (int)(Math.random() * 9000 + 1000);
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.address = address;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
    public String getPhone() { return phone; }
    public void setPhone(String p) { this.phone = p; }
    public String getEmail() { return email; }
    public void setEmail(String e) { this.email = e; }
    public String getAddress() { return address; }
    public void setAddress(String a) { this.address = a; }
    public List<RentalRecord> getRentalHistory() { return Collections.unmodifiableList(rentalHistory); }
    public void addRental(RentalRecord rec) { rentalHistory.add(rec); }
    public void removeRental(RentalRecord rec) { rentalHistory.remove(rec); }
}
