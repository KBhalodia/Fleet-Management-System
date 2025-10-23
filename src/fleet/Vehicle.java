package fleet;

import util.Date;

/**
 * The Vehicle class represents a generic vehicle in the RU Fleet system.
 * It stores the common attributes shared by all vehicle types and defines
 * abstract methods for calculating charges and surcharges.
 *
 * @author Kareena Doda, Kavya Bhalodia
 */
public abstract class Vehicle implements Comparable<Vehicle> {

    // ============================
    // Instance Variables (protected as required)
    // ============================
    protected String plate;     // license plate number
    protected Date obtained;    // date vehicle was obtained
    protected Make make;        // car make (FORD, CHEVY, TOYOTA, HONDA)
    protected int mileage;      // current odometer reading
    protected Campus campus;    // NEW: location of the vehicle

    // ============================
    // Constants
    // ============================
    protected static final int PLATE_LENGTH = 6;  // license plate must be exactly 6 characters

    // ============================
    // Constructor
    // ============================
    /**
     * Constructs a Vehicle object with the specified details.
     *
     * @param plate    6-character license plate (5 digits + S/D/X)
     * @param obtained the date obtained
     * @param make     the car make
     * @param mileage  current odometer reading
     * @param campus   campus where the vehicle is currently parked
     */
    public Vehicle(String plate, Date obtained, Make make, int mileage, Campus campus) {
        this.plate = plate;
        this.obtained = obtained;
        this.make = make;
        this.mileage = mileage;
        this.campus = campus;
    }

    // ============================
    // Abstract Methods
    // ============================

    /**
     * Calculates the charge for a trip based on mileage used.
     * @param mileageUsed miles driven
     * @return charge in dollars
     */
    public abstract double charge(int mileageUsed);

    /**
     * Calculates the surcharge for a trip.
     * @param mileageUsed miles driven
     * @param surchargeApplies true if surcharge condition is met
     * @return surcharge in dollars
     */
    public abstract double surcharge(int mileageUsed, boolean surchargeApplies);

    // ============================
    // Getters and Setters
    // ============================

    /**
     * Returns the vehicle's license plate number.
     * @return the plate string
     */
    public String getPlate() { return plate; }
    /**
     * Returns the date the vehicle was obtained.
     * @return the obtained date
     */
    public Date getObtained() { return obtained; }
    /**
     * Returns the make (manufacturer) of the vehicle.
     * @return the vehicle make
     */
    public Make getMake() { return make; }
    /**
     * Returns the current odometer reading of the vehicle.
     * @return current mileage
     */
    public int getMileage() { return mileage; }
    /**
     * Returns the vehicle’s current campus.
     * @return the campus location
     */
    public Campus getCampus() { return campus; }
    /**
     * Updates the current odometer reading of the vehicle.
     * @param mileage new odometer reading
     */
    public void setMileage(int mileage) { this.mileage = mileage; }
    /**
     * Updates the current campus location of the vehicle.
     * @param campus new campus
     */
    public void setCampus(Campus campus) { this.campus = campus; }

    // ============================
    // Equality, Comparison, String Representation
    // ============================

    /**
     * Two vehicles are equal if they have the same license plate.
     * @param obj object to compare
     * @return true if same plate, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Vehicle)) return false;
        Vehicle other = (Vehicle) obj;
        return this.plate.equalsIgnoreCase(other.plate);
    }

    /**
     * Returns the hash code for this vehicle, based on its plate number.
     * @return the hash code value
     */
    @Override
    public int hashCode() {
        return plate.toLowerCase().hashCode();
    }

    /**
     * Compares this vehicle to another by license plate (lexicographically).
     * @param other another Vehicle
     * @return negative if less, 0 if equal, positive if greater
     */
    @Override
    public int compareTo(Vehicle other) {
        return this.plate.compareTo(other.plate);
    }

    /**
     * Returns a formatted string representation of the vehicle.
     * Example: 80671S[HONDA:utility] 9/9/2022 [mileage:33220] [Livingston:New Brunswick]
     * @return formatted description
     */
    @Override
    public String toString() {
        String typeLower = this.getClass().getSimpleName().toLowerCase();
        String campusStr = campus == null ? "UNKNOWN" : capitalize(campus.name().toLowerCase());
        String cityStr = campus == null ? "UNKNOWN" : campus.getCity();
        return plate + "[" + make + ":" + typeLower + "] " + obtained
                + " [mileage:" + mileage + "] [" + campusStr + ":" + cityStr + "]";
    }

    // ============================
    // Helper
    // ============================

    /** Capitalizes the first letter of a string. */
    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
