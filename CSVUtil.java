import java.io.*;
import java.util.*;
import java.lang.reflect.Field;

public final class CSVUtil {
    private CSVUtil() {}

    public static List<Vehicle> loadVehicles(String path) throws IOException {
        List<Vehicle> list = new ArrayList<>();
        File file = new File(path);
        if (!file.exists()) return list;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",", 8);
                if (parts.length < 8) continue;

                String id = parts[0];
                String brand = parts[1];
                String model = parts[2];
                int year = Integer.parseInt(parts[3]);
                String type = parts[4];
                String specific = parts[5];
                boolean rented = Boolean.parseBoolean(parts[6]);
                String customerId = parts[7];

                Vehicle v = null;
                switch (type) {
                    case "Car":
                        String[] carParts = specific.split(";");
                        if (carParts.length < 2) continue;
                        v = new Car(brand, model, year, Integer.parseInt(carParts[0]), Double.parseDouble(carParts[1]));
                        break;
                    case "Bike":
                        String[] bikeParts = specific.split(";");
                        if (bikeParts.length < 2) continue;
                        v = new Bike(brand, model, year, bikeParts[0].equals("1"), Double.parseDouble(bikeParts[1]));
                        break;
                    case "Truck":
                        String[] truckParts = specific.split(";");
                        if (truckParts.length < 2) continue;
                        v = new Truck(brand, model, year, Integer.parseInt(truckParts[0]), Double.parseDouble(truckParts[1]));
                        break;
                }
                
                if (v != null) {
                    setId(v, id);
                    if (rented) v.rent(customerId);
                    list.add(v);
                }
            }
        }
        return list;
    }

    public static void saveVehicles(String path, List<Vehicle> list) throws IOException {
        ensureDirectory(path);
        try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {
            for (Vehicle v : list) pw.println(v.toCSV());
        }
    }

    public static List<Customer> loadCustomers(String path) throws IOException {
        List<Customer> list = new ArrayList<>();
        File file = new File(path);
        if (!file.exists()) return list;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(",", 5);
                if (p.length < 5) continue;
                Customer c = new Customer(p[1], p[2], p[3], p[4]);
                setId(c, p[0]);
                list.add(c);
            }
        }
        return list;
    }

    public static void saveCustomers(String path, List<Customer> list) throws IOException {
        ensureDirectory(path);
        try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {
            for (Customer c : list) {
                pw.println(String.format("%s,%s,%s,%s,%s", c.getId(), c.getName(), c.getPhone(), c.getEmail(), c.getAddress()));
            }
        }
    }

    public static List<RentalRecord> loadRentals(String path) throws IOException {
        List<RentalRecord> list = new ArrayList<>();
        File file = new File(path);
        if (!file.exists()) return list;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    RentalRecord r = RentalRecord.fromCSV(line);
                    if (r != null) list.add(r);
                }
            }
        }
        return list;
    }

    public static void saveRentals(String path, List<RentalRecord> list) throws IOException {
        ensureDirectory(path);
        try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {
            for (RentalRecord r : list) pw.println(r.toCSV());
        }
    }

    private static void setId(Object obj, String id) {
        try {
            Field f;
            if (obj instanceof Customer) {
                f = obj.getClass().getDeclaredField("id");
            } else {
                f = obj.getClass().getSuperclass().getDeclaredField("id");
            }
            f.setAccessible(true);
            f.set(obj, id);
        } catch (Exception ignored) {}
    }

    private static void ensureDirectory(String path) {
        File file = new File(path);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
    }
}
