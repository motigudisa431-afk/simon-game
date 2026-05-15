import java.util.*;
import java.io.*;
import java.time.LocalDate;

public class Main {
    private static final String VEHICLES_FILE = "data/vehicles.csv";
    private static final String CUSTOMERS_FILE = "data/customers.csv";
    private static final String RENTALS_FILE = "data/rentals.csv";

    private static List<Vehicle> vehicles = new ArrayList<>();
    private static List<Customer> customers = new ArrayList<>();
    private static List<RentalRecord> rentals = new ArrayList<>();
    private static final Scanner SC = new Scanner(System.in);

    public static void main(String[] args) {
        loadData();
        boolean running = true;
        while (running) {
            showMenu();
            int choice = readInt("Select option: ");
            switch (choice) {
                case 1 -> addCustomer();
                case 2 -> addVehicle();
                case 3 -> rentVehicle();
                case 4 -> returnVehicle();
                case 5 -> displayVehicles();
                case 6 -> displayCustomers();
                case 7 -> searchVehicle();
                case 8 -> updateVehicle();
                case 9 -> deleteVehicle();
                case 10 -> sortVehicles();
                case 11 -> showVehicleDetails();
                case 12 -> searchCustomer();
                case 0 -> {
                    saveData();
                    System.out.println("Data saved. Good-bye!");
                    running = false;
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private static void showMenu() {
        System.out.println("\n=== Vehicle Rental System ===");
        System.out.println("1) Register Customer");
        System.out.println("2) Register Vehicle");
        System.out.println("3) Rent Vehicle");
        System.out.println("4) Return Vehicle");
        System.out.println("5) List All Vehicles");
        System.out.println("6) List All Customers");
        System.out.println("7) Search Vehicle (ID or Brand)");
        System.out.println("8) Update Vehicle");
        System.out.println("9) Delete Vehicle");
        System.out.println("10) Sort Vehicles");
        System.out.println("11) Vehicle Details & History");
        System.out.println("12) Search Customer (ID or Name)");
        System.out.println("0) Exit");
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(SC.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Enter a number.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(SC.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Enter a decimal number.");
            }
        }
    }

    private static String readString(String prompt) {
        System.out.print(prompt);
        return SC.nextLine().trim();
    }

    private static void loadData() {
        try {
            vehicles = CSVUtil.loadVehicles(VEHICLES_FILE);
            customers = CSVUtil.loadCustomers(CUSTOMERS_FILE);
            rentals = CSVUtil.loadRentals(RENTALS_FILE);
            for (RentalRecord r : rentals) {
                customers.stream()
                        .filter(c -> c.getId().equals(r.getCustomerId()))
                        .findFirst()
                        .ifPresent(c -> c.addRental(r));
            }
        } catch (IOException e) {
            System.out.println("Starting with fresh data.");
        }
    }

    private static void saveData() {
        try {
            CSVUtil.saveVehicles(VEHICLES_FILE, vehicles);
            CSVUtil.saveCustomers(CUSTOMERS_FILE, customers);
            CSVUtil.saveRentals(RENTALS_FILE, rentals);
        } catch (IOException e) {
            System.out.println("Error saving: " + e.getMessage());
        }
    }

    private static void addCustomer() {
        System.out.println("\n--- Register Customer ---");
        String name = readString("Name: ");
        String phone = readString("Phone: ");
        String email = readString("Email: ");
        String address = readString("Address: ");
        customers.add(new Customer(name, phone, email, address));
        saveData();
        System.out.println("Customer registered.");
    }

    private static void addVehicle() {
        System.out.println("\n--- Register Vehicle ---");
        System.out.println("1) Car  2) Bike  3) Truck");
        int type = readInt("Type: ");
        String brand = readString("Brand: ");
        String model = readString("Model: ");
        int year = readInt("Year: ");
        switch (type) {
            case 1 -> {
                int doors = readInt("Doors: ");
                double rate = readDouble("Daily Rate: ");
                vehicles.add(new Car(brand, model, year, doors, rate));
            }
            case 2 -> {
                boolean pedals = readString("Has pedals? (y/n): ").equalsIgnoreCase("y");
                double rate = readDouble("Hourly Rate: ");
                vehicles.add(new Bike(brand, model, year, pedals, rate));
            }
            case 3 -> {
                int capacity = readInt("Cargo Capacity (kg): ");
                double rate = readDouble("Daily Rate: ");
                vehicles.add(new Truck(brand, model, year, capacity, rate));
            }
            default -> System.out.println("Invalid type.");
        }
        saveData();
    }

    private static void rentVehicle() {
        System.out.println("\n--- Rent Vehicle ---");
        String vQuery = readString("Enter Vehicle Brand or Model: ").toLowerCase();
        Vehicle v = vehicles.stream()
                .filter(veh -> (veh.getBrand().toLowerCase().contains(vQuery) || veh.getModel().toLowerCase().contains(vQuery)) && !veh.isRented())
                .findFirst().orElse(null);
        
        if (v == null) {
            System.out.println("Vehicle not found or already rented.");
            return;
        }
        System.out.println("Found Vehicle: " + v.getBrand() + " " + v.getModel() + " [" + v.getId() + "]");

        String cQuery = readString("Enter Customer Name: ").toLowerCase();
        Customer c = customers.stream()
                .filter(cust -> cust.getName().toLowerCase().contains(cQuery))
                .findFirst().orElse(null);

        if (c == null) {
            System.out.println("Customer not found.");
            return;
        }
        System.out.println("Found Customer: " + c.getName() + " [" + c.getId() + "]");

        int days = readInt("Rental duration (days): ");
        System.out.printf("Estimated cost: $%.2f%n", v.calculateRentalCost(days));
        
        v.rent(c.getId());
        RentalRecord record = new RentalRecord(v.getId(), c.getId(), LocalDate.now());
        rentals.add(record);
        c.addRental(record);
        saveData();
        System.out.println("Rental started successfully!");
    }

    private static void returnVehicle() {
        System.out.println("\n--- Return Vehicle ---");
        String vQuery = readString("Enter Vehicle Brand or Model: ").toLowerCase();
        Vehicle v = vehicles.stream()
                .filter(veh -> (veh.getBrand().toLowerCase().contains(vQuery) || veh.getModel().toLowerCase().contains(vQuery)) && veh.isRented())
                .findFirst().orElse(null);

        if (v == null) { System.out.println("Vehicle not found or not rented."); return; }

        RentalRecord active = rentals.stream()
                .filter(r -> r.getVehicleId().equals(v.getId()) && r.getReturnDate() == null)
                .findFirst().orElse(null);
        if (active == null) return;

        int days = readInt("Days used: ");
        double cost = v.calculateRentalCost(days);
        
        v.returnVehicle();
        rentals.remove(active);
        RentalRecord completed = new RentalRecord(active.getVehicleId(), active.getCustomerId(), active.getRentDate(), LocalDate.now(), cost);
        rentals.add(completed);
        
        Customer cust = findCustomer(active.getCustomerId());
        if (cust != null) {
            cust.removeRental(active);
            cust.addRental(completed);
        }
        
        saveData();
        System.out.printf("Final cost: $%.2f. Vehicle returned.%n", cost);
    }

    private static void displayVehicles() {
        System.out.printf("%-10s | %-10s | %-10s | %-6s | %-8s%n", "ID", "Brand", "Model", "Year", "Status");
        for (Vehicle v : vehicles) {
            System.out.printf("%-10s | %-10s | %-10s | %-6d | %-8s%n", 
                v.getId(), v.getBrand(), v.getModel(), v.getYear(), v.isRented() ? "RENTED" : "AVAILABLE");
        }
    }

    private static void displayCustomers() {
        for (Customer c : customers) System.out.println(c.getId() + " - " + c.getName());
    }

    private static void searchVehicle() {
        System.out.println("\n--- Search Vehicle ---");
        String query = readString("Enter ID or Brand: ").toLowerCase();
        vehicles.stream()
                .filter(v -> v.getId().toLowerCase().contains(query) || v.getBrand().toLowerCase().contains(query))
                .forEach(v -> System.out.println(v.getId() + " | " + v.getBrand() + " " + v.getModel()));
    }

    private static void searchCustomer() {
        System.out.println("\n--- Search Customer ---");
        String query = readString("Enter ID or Name: ").toLowerCase();
        customers.stream()
                .filter(c -> c.getId().toLowerCase().contains(query) || c.getName().toLowerCase().contains(query))
                .forEach(c -> System.out.println(c.getId() + " | " + c.getName()));
    }

    private static void updateVehicle() {
        String id = readString("ID: ");
        Vehicle v = findVehicle(id);
        if (v == null) return;
        v.setBrand(readString("New Brand ("+v.getBrand()+"): "));
        v.setModel(readString("New Model ("+v.getModel()+"): "));
        saveData();
        System.out.println("Updated.");
    }

    private static void deleteVehicle() {
        String id = readString("ID: ");
        if (readString("Confirm delete? (y/n): ").equalsIgnoreCase("y")) {
            vehicles.removeIf(v -> v.getId().equals(id));
            saveData();
            System.out.println("Deleted.");
        }
    }

    private static void sortVehicles() {
        vehicles.sort(Comparator.comparing(Vehicle::getBrand));
        System.out.println("Sorted by brand.");
    }

    private static void showVehicleDetails() {
        String id = readString("ID: ");
        Vehicle v = findVehicle(id);
        if (v == null) return;
        System.out.println("Vehicle: " + v.getBrand() + " " + v.getModel());
        System.out.println("History:");
        rentals.stream().filter(r -> r.getVehicleId().equals(v.getId())).forEach(r -> 
            System.out.printf("- Customer: %s, Paid: $%.2f, Dates: %s to %s%n", 
                r.getCustomerId(), r.getAmountPaid(), r.getRentDate(), r.getReturnDate()));
    }

    private static Vehicle findVehicle(String id) {
        return vehicles.stream().filter(v -> v.getId().equals(id)).findFirst().orElse(null);
    }

    private static Customer findCustomer(String id) {
        return customers.stream().filter(c -> c.getId().equals(id)).findFirst().orElse(null);
    }
}
