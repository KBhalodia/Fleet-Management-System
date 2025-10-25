package fleet;

import util.Date;
import util.List;
import util.Sort;

/**
 * The Reservation class extends {@code List<Booking>} to manage
 * all vehicle reservations. It provides validation to prevent
 * duplicate or conflicting bookings and supports various sorted
 * printing formats used by the Frontend.
 *
 * <p><b>Project 2 Requirement #14(d):</b>
 * Implements methods for booking validation and printing
 * using {@link util.Sort}.</p>
 *
 * @author Kareena Doda
 * @author Kavya Bhalodia
 */

public class Reservation extends List<Booking> {

    /**
     * Attempts to add a booking and returns a message describing the result.
     * (GUI-safe: no System.out)
     */
    public String addBooking(Booking booking) {
        if (contains(booking)) {
            return "Booking already exists for " + booking.getVehicle().getPlate() + ".";
        }
        for (Booking existing : this) {
            if (existing.getVehicle().equals(booking.getVehicle()) && overlaps(existing, booking)) {
                return booking.getVehicle().getPlate() + " - booking with "
                        + booking.getBegin() + " ~ " + booking.getEnd() + " not available.";
            }
        }

        Date begin = booking.getBegin();
        Date end = booking.getEnd();

        if (begin.isBeyondThreeMonths()) {
            return begin + " - beginning date beyond 3 months.";
        }
        if (end.daysBetween(begin) > 7) {
            return begin + " ~ " + end + " - duration more than a week.";
        }

        super.add(booking);   // actually add it
        return "Booking added successfully for " + booking.getVehicle().getPlate() + ".";
    }

    /**
     * Determines whether two bookings overlap in their date ranges.
     * @param b1 the first booking
     * @param b2 the second booking
     * @return true if the bookings overlap; false otherwise
     */

    private boolean overlaps(Booking b1, Booking b2) {
        return !(b1.getEnd().compareTo(b2.getBegin()) < 0 || b2.getEnd().compareTo(b1.getBegin()) < 0);
    }



    public Booking findBookingByVehicleAndEnd(Vehicle vehicle, Date endDate) {
        for (Booking b : this) {
            if (b.getVehicle().equals(vehicle) && b.getEnd().equals(endDate)) {
                return b;
            }
        }
        return null;
    }

    /**
     * Finds an active booking for the given vehicle, regardless of end date.
     * Used by the Return Vehicle command.
     */
    public Booking findByVehicle(Vehicle vehicle) {
        for (Booking b : this) {
            if (b.getVehicle().equals(vehicle)) {
                return b;
            }
        }
        return null;
    }
    /**
     * Checks whether the given booking has the earliest ending date
     * among all current bookings.
     * @param booking the booking to check
     * @return true if it is the earliest ending booking; false otherwise
     */
    public boolean isEarliestEnd(Booking booking) {
        if (isEmpty()) return false;
        Date earliest = get(0).getEnd();
        for (Booking b : this) {
            if (b.getEnd().compareTo(earliest) < 0) {
                earliest = b.getEnd();
            }
        }
        return booking.getEnd().compareTo(earliest) == 0;
    }

    /**
     * Determines if there are any existing bookings for a given vehicle.
     * @param v the vehicle to check
     * @return true if the vehicle has one or more bookings; false otherwise
     */
    public boolean hasBookingsForVehicle(Vehicle v) {
        for (Booking b : this) {
            if (b.getVehicle().equals(v)) return true;
        }
        return false;
    }

    /** Checks if vehicle is booked in date range */
    public boolean isVehicleBooked(Vehicle v, Date start, Date end) {
        for (Booking b : this) {
            if (b.getVehicle().equals(v) &&
                    !(b.getEnd().compareTo(start) < 0 || b.getBegin().compareTo(end) > 0)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks whether the given employee has an existing booking that
     * conflicts with the specified date range.
     * @param e the employee to check
     * @param start the beginning of the proposed booking
     * @param end the end of the proposed booking
     * @return true if a conflicting booking exists; false otherwise
     */
    public boolean hasEmployeeConflict(Employee e, Date start, Date end) {
        for (Booking b : this) {
            if (b.getEmployee().equals(e) &&
                    !(b.getEnd().compareTo(start) < 0 || b.getBegin().compareTo(end) > 0)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns bookings ordered by city, plate, and beginning date.
     */
    public String printByCityPlateDate() {
        if (isEmpty()) return "There is no booking record";

        Sort.sort(this, (b1, b2) -> {
            int cityCmp = Integer.compare(cityOrder(b1.getVehicle().getCampus()),
                    cityOrder(b2.getVehicle().getCampus()));
            if (cityCmp != 0) return cityCmp;
            int plateCmp = b1.getVehicle().getPlate().compareTo(b2.getVehicle().getPlate());
            if (plateCmp != 0) return plateCmp;
            return b1.getBegin().compareTo(b2.getBegin());
        });

        StringBuilder sb = new StringBuilder();
        for (Booking b : this) sb.append(b).append("\n");
        return sb.toString();
    }

    /**
     * Defines sorting order for campuses by city:
     * Camden → New Brunswick → Newark.
     * @param c the campus
     * @return a numeric rank used for sorting
     */

    private int cityOrder(Campus c) {
        String city = c.getCity();
        if (city.equals("Camden")) return 1;
        if (city.equals("New Brunswick")) return 2;
        if (city.equals("Newark")) return 3;
        return 4;
    }

    /** Prints by department and employee. */
    public String printByDept() {
        if (isEmpty()) return "There is no booking record.";

        StringBuilder sb = new StringBuilder();
        sb.append(printDept("Business Analytics and Information Technology",
                Employee.CERAVOLO));
        sb.append(printDept("Computer Science", Employee.PATEL, Employee.ZIMNES));
        sb.append(printDept("Electrical Engineering", Employee.HARPER, Employee.LIM));
        sb.append(printDept("Information Technology and Informatics", Employee.KAUR));
        sb.append(printDept("Mathematics", Employee.RAMESH, Employee.TAYLOR));
        return sb.toString();
    }

    private String printDept(String deptName, Employee... emps) {
        StringBuilder sb = new StringBuilder();
        sb.append("--").append(deptName).append("--\n");
        for (Booking b : this) {
            for (Employee e : emps) {
                if (b.getEmployee() == e) {
                    sb.append("\t").append(b).append("\n");
                }
            }
        }
        return sb.toString();
    }

    /**
     * Prints all bookings grouped by department and ordered by employee name.
     * Corresponds to the PD command.
     */

    public String printByDeptAndEmployee() {
        if (isEmpty()) return "There is no booking record.";

        List<Booking> allBookings = new List<>();
        for (Booking b : this) allBookings.add(b);

        Sort.sort(allBookings, (b1, b2) -> {
            int deptCmp = b1.getEmployee().getDept().name()
                    .compareTo(b2.getEmployee().getDept().name());
            if (deptCmp != 0) return deptCmp;
            return b1.getEmployee().name().compareTo(b2.getEmployee().name());
        });

        StringBuilder sb = new StringBuilder();
        Department currentDept = null;
        for (Booking b : allBookings) {
            if (currentDept != b.getEmployee().getDept()) {
                currentDept = b.getEmployee().getDept();
                sb.append("--").append(currentDept).append("--\n");
            }
            sb.append("\t").append(b).append("\n");
        }
        return sb.toString();
    }

}
