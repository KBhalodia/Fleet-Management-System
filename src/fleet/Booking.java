
package fleet;

import util.Date;

/**
 * Represents a single booking (reservation) of a vehicle by an employee.
 * Stores the beginning and ending dates, the vehicle, the employee, and the drop-off campus.
 * Two bookings are equal if they have the same vehicle, beginning, and ending dates.
 *
 * @author Kareena Doda, Kavya Bhalodia
 */
public class Booking {
    /** The beginning date of the booking. */
    private Date begin;
    /** The ending date of the booking. */
    private Date end;
    /** The employee who made the booking. */
    private Employee employee;
    /** The vehicle being booked. */
    private Vehicle vehicle;
    /** The campus where the vehicle will be dropped off. */
    private Campus dropoff;  // new: Required by spec #14c

    /**
     * Constructs a booking.
     *
     * @param begin     the start date of the booking
     * @param end       the end date of the booking
     * @param vehicle   the vehicle being booked
     * @param employee  the employee who made the booking
     * @param dropoff   the campus where vehicle will be dropped off
     */
    public Booking(Date begin, Date end, Vehicle vehicle, Employee employee, Campus dropoff) {
        this.begin = begin;
        this.end = end;
        this.vehicle = vehicle;
        this.employee = employee;
        this.dropoff = dropoff;
    }
    /**
     * Returns the beginning date of this booking.
     * @return the start date
     */
    public Date getBegin() {
        return begin;
    }
    /**
     * Returns the ending date of this booking.
     * @return the end date
     */
    public Date getEnd() {
        return end;
    }
    /**
     * Returns the vehicle associated with this booking.
     * @return the booked vehicle
     */
    public Vehicle getVehicle() {
        return vehicle;
    }
    /**
     * Returns the employee who made this booking.
     * @return the employee
     */
    public Employee getEmployee() {
        return employee;
    }
    /**
     * Returns the campus where the vehicle will be dropped off.
     * @return the drop-off campus
     */
    public Campus getDropoff() {
        return dropoff;
    }

    /**
     * Determines whether this booking equals another object.
     * Two bookings are equal if they have the same vehicle,
     * beginning date, and ending date.
     *
     * @param obj the object to compare
     * @return true if both bookings refer to the same trip; false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Booking)) {
            return false;
        }
        Booking other = (Booking) obj;
        return this.vehicle.equals(other.vehicle)
                && this.begin.equals(other.begin)
                && this.end.equals(other.end);
    }

    /**
     * Returns string representation for Project 2.
     * Format: 71707X:TOYOTA [Cook:New Brunswick] 11/3/2025 ~ 11/3/2025 [drop off:Cook] [RAMESH]
     */
    @Override
    public String toString() {
        String vehicleInfo = vehicle.getPlate() + ":" + vehicle.getMake();
        String campusInfo = "[" + capitalize(vehicle.getCampus().name()) + ":"
                + vehicle.getCampus().getCity() + "]";
        String dates = begin + " ~ " + end;
        String dropInfo = "[drop off:" + capitalize(dropoff.name()) + "]";
        String empInfo = "[" + employee.name() + "]";

        return vehicleInfo + " " + campusInfo + " " + dates + " " + dropInfo + " " + empInfo;
    }

    /** Helper to capitalize first letter */
    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1).toLowerCase();
    }

}