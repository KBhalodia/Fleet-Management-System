package fleet;

import util.Date;
import util.List;
import java.io.File;
import java.util.Scanner;
import util.Sort;

/**
 * The Fleet class extends List<Vehicle> to manage a collection of vehicles.
 * It provides fleet-specific operations like searching by plate and printing.
 *
 * Project 2 Requirement #14(e): sorting implemented using {@link util.Sort}.
 *
 * @author Kareena Doda
 * @author Kavya Bhalodia
 */
public class Fleet extends List<Vehicle> {

    /**
     * Adds a new vehicle to the fleet if it does not already exist.
     * @param vehicle the vehicle to add
     * @return a message describing the result of the operation
     */
    public String addVehicle(Vehicle vehicle) {
        if (contains(vehicle)) {
            return vehicle.getPlate() + " already exists in the fleet.";
        }
        super.add(vehicle);
        return vehicle + " has been added to the fleet.";
    }
    /**
     * Removes the specified vehicle from the fleet.
     * @param vehicle the vehicle to remove
     */
    public void remove(Vehicle vehicle) {
        super.remove(vehicle);
    }
    /**
     * Searches for a vehicle in the fleet by its license plate.
     * @param plate the 6-character license plate
     * @return the matching Vehicle, or {@code null} if not found
     */
    public Vehicle getVehicleByPlate(String plate) {
        for (Vehicle v : this) {
            if (v.getPlate().equalsIgnoreCase(plate)) {
                return v;
            }
        }
        return null;
    }
    /**
     * Loads vehicles from the provided {@link Scanner}.
     * Each line must contain: plate date make mileage campus.
     * Skips duplicates and malformed lines.
     *
     * @param scanner the scanner reading from {@code vehicles.txt}
     * @return number of vehicles successfully loaded
     */
    public int load(Scanner scanner) {
        int count = 0;
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) continue;

            try {
                String[] tokens = line.split("\\s+");
                String plate = tokens[0];
                Date obtained = parseDate(tokens[1]);
                Make make = Make.valueOf(tokens[2].toUpperCase());
                int mileage = Integer.parseInt(tokens[3]);
                Campus campus = Campus.valueOf(tokens[4].toUpperCase());

                Vehicle v = createVehicle(plate, obtained, make, mileage, campus);
                if (v != null && !contains(v)) {
                    super.add(v);
                    count++;
                }
            } catch (Exception e) {
                // Invalid line format or data — ignore this vehicle
            }
        }
        return count;
    }
    /**
     * Wrapper for GUI integration — allows loading directly from FileChooser.
     */
    public int load(File file) {
        try (Scanner scanner = new Scanner(file)) {
            return load(scanner);
        } catch (Exception e) {
            return 0;  // Return 0 if file not found or invalid
        }
    }
    /**
     * Parses a date in the format M/D/YYYY into a {@link util.Date} object.
     * @param input the date string
     * @return the parsed Date
     */

    /** Converts "MM/DD/YYYY" into a valid Date object with validation */
    public static Date parseDate(String input) {
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("Date field cannot be empty.");
        }

        String[] parts = input.trim().split("/");
        if (parts.length != 3) {
            throw new IllegalArgumentException(input + " - invalid calendar date.");
        }

        int month, day, year;
        try {
            month = Integer.parseInt(parts[0]);
            day   = Integer.parseInt(parts[1]);
            year  = Integer.parseInt(parts[2]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(input + " - invalid calendar date.");
        }

        Date date = new Date(month, day, year);

        if (!date.isValid()) {
            throw new IllegalArgumentException(input + " - invalid calendar date.");
        }

        return date;
    }
    /**
     * Creates the correct subclass of {@link Vehicle}
     * based on the final character of the plate (S/D/X).
     *
     * @param plate    license plate
     * @param obtained date obtained
     * @param make     vehicle make
     * @param mileage  odometer reading
     * @param campus   current campus
     * @return the created Vehicle, or {@code null} if type invalid
     */
    private Vehicle createVehicle(String plate, Date obtained, Make make, int mileage, Campus campus) {
        char type = plate.charAt(plate.length() - 1);
        switch (type) {
            case 'S': return new Sedan(plate, obtained, make, mileage, campus);
            case 'D': return new Utility(plate, obtained, make, mileage, campus);
            case 'X': return new Truck(plate, obtained, make, mileage, campus);
            default: return null;
        }
    }

    /**
     * Prints vehicles ordered by city, make, date obtained (PF command).
     * Sorting implemented via {@link util.Sort}.
     */
    public String printByCityMakeDate() {
        if (isEmpty()) {
            return "There is no vehicle in the fleet.";
        }

        StringBuilder result = new StringBuilder();
        result.append("*List of vehicles in the fleet, ordered by location/make/date obtained.\n");

        Sort.sort(this, (v1, v2) -> {
            int cityCmp = Integer.compare(cityOrder(v1.getCampus()), cityOrder(v2.getCampus()));
            if (cityCmp != 0) return cityCmp;
            int makeCmp = v1.getMake().name().compareTo(v2.getMake().name());
            if (makeCmp != 0) return makeCmp;
            return v1.getObtained().compareTo(v2.getObtained());
        });

        for (Vehicle v : this) {
            result.append(v).append("\n");
        }
        result.append("*end of list.\n");
        return result.toString();
    }

    /**
     * Defines the correct order of city locations for sorting.
     * Camden → New Brunswick → Newark.
     * @param c the campus
     * @return numeric rank used for ordering
     */
    private int cityOrder(Campus c) {
        String city = c.getCity();
        if (city.equals("Camden")) return 1;
        if (city.equals("New Brunswick")) return 2;
        if (city.equals("Newark")) return 3;
        return 4;
    }

    /**
     * Finds a vehicle in the fleet by its license plate.
     * @param plate the license plate to search for
     * @return the Vehicle if found, otherwise null
     */
    public Vehicle findVehicleByPlate(String plate) {
        for (Vehicle v : this) {
            if (v.getPlate().equalsIgnoreCase(plate)) {
                return v;
            }
        }
        return null; // not found
    }

}
