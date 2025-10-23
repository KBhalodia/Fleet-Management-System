package fleet;

import util.Date;

/**
 * Represents a completed trip, storing booking details, mileage info, and surcharge flag.
 * Two trips are equal if they have the same booking details.
 *
 * @author Kareena Doda and Kavya Bhalodia
 */
public class Trip {

    private Booking booking;
    private int beginMileage;
    private int endMileage;
    private boolean surcharge;
    private Campus pickupCampus; // track actual pickup campus
    /**
     * Constructs a completed trip using booking and mileage details.
     * Determines if a surcharge applies based on campus locations.
     *
     * @param booking the booking associated with this trip
     * @param beginMileage the mileage before the trip
     * @param endMileage the mileage after the trip
     */
    public Trip(Booking booking, int beginMileage, int endMileage) {
        this.booking = booking;
        this.beginMileage = beginMileage;
        this.endMileage = endMileage;

        Campus pickup = booking.getVehicle().getCampus();
        Campus dropoff = booking.getDropoff();
        this.pickupCampus = pickup;
        this.surcharge = !pickup.equals(dropoff);
    }
    /**
     * Updates the pickup campus for this trip.
     * @param pickupCampus the new pickup campus
     */
    public void setPickupCampus(Campus pickupCampus) {
        this.pickupCampus = pickupCampus;
    }
    /**
     * Returns the booking details associated with this trip.
     * @return the booking object
     */
    public Booking getBooking() { return booking; }
    /**
     * Returns the total mileage used during this trip.
     * @return mileage difference (endMileage - beginMileage)
     */
    public int getMileageUsed() { return endMileage - beginMileage; }
    /**
     * Indicates whether a surcharge applies to this trip.
     * @return true if surcharge applies; false otherwise
     */
    public boolean hasSurcharge() { return surcharge; }
    /**
     * Returns the vehicle used for this trip.
     * @return the vehicle object
     */
    public Vehicle getVehicle() { return booking.getVehicle(); }
    /**
     * Returns the employee who completed this trip.
     * @return the employee
     */
    public Employee getEmployee() { return booking.getEmployee(); }
    /**
     * Returns the pickup campus where this trip began.
     * @return the pickup campus
     */
    public Campus getPickupCampus() { return pickupCampus; }
    /**
     * Compares this trip with another object for equality.
     * Two trips are equal if they share the same booking.
     *
     * @param obj the object to compare
     * @return true if both trips have the same booking; false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Trip)) return false;
        Trip other = (Trip) obj;
        return this.booking.equals(other.booking);
    }

    /**
     * Returns a formatted string representation of this trip,
     * showing both pickup and drop-off locations.
     *
     * Example:
     * <pre>
     * 58718D 10/27/2025 ~ 10/27/2025 mileage(old): 64390 mileage(new): 64500
     * mileage(used): 110 [dropped off: Cook**] [picked up: Busch]
     * </pre>
     *
     * @return formatted trip details
     */
    @Override
    public String toString() {
        int used = endMileage - beginMileage;
        String pickup = capitalize(pickupCampus.name());
        String dropoff = capitalize(booking.getDropoff().name());
        String dropoffStr = surcharge ? dropoff + "**" : dropoff;

        return booking.getVehicle().getPlate() + " "
                + booking.getBegin() + " ~ " + booking.getEnd()
                + " mileage(old): " + beginMileage
                + " mileage(new): " + endMileage
                + " mileage(used): " + used
                + " [dropped off: " + dropoffStr + "]"
                + " [picked up: " + pickup + "]";
    }

    /**
     * Returns string representation without pickup location for PT command
     */
    public String toStringWithoutPickup() {
        int used = endMileage - beginMileage;
        String dropoff = capitalize(booking.getDropoff().name());
        String dropoffStr = surcharge ? dropoff + "**" : dropoff;

        return booking.getVehicle().getPlate() + " "
                + booking.getBegin() + " ~ " + booking.getEnd()
                + " mileage(old): " + beginMileage
                + " mileage(new): " + endMileage
                + " mileage(used): " + used
                + " [dropped off: " + dropoffStr + "]";
    }
    /**
     * Capitalizes the first letter of a string.
     * @param s the string to capitalize
     * @return the capitalized string
     */
    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1).toLowerCase();
    }
}
