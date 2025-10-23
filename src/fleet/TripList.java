package fleet;

import util.Date;
import util.List;
import java.text.DecimalFormat;
import util.Sort;

/**
 * The TripList class extends List<Trip> to manage completed trips.
 * Provides trip archiving and cost reporting functionality.
 *
 * Project 2 Requirement #14(f): sorting implemented using {@link util.Sort}.
 *
 * @author Kareena Doda, Kavya Bhalodia
 */
public class TripList extends List<Trip> {


    /**
     * Returns a formatted list of all completed trips ordered by license plate and ending date.
     * Corresponds to the PT command.
     * @return a string representation of the completed trips.
     */
    public String print() {
        if (isEmpty()) {
            return "No completed trips to display.\n";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("*List of completed trips ordered by license plate and ending date.\n");

        // Sort by plate then end date
        Sort.sort(this, (t1, t2) -> {
            int plateCmp = t1.getVehicle().getPlate().compareTo(t2.getVehicle().getPlate());
            if (plateCmp != 0) return plateCmp;
            return t1.getBooking().getEnd().compareTo(t2.getBooking().getEnd());
        });

        for (Trip t : this) {
            sb.append(t.toStringWithoutPickup()).append("\n");
        }

        sb.append("*end of list.\n");
        return sb.toString();
    }

    /**
     * Completes a trip by updating the vehicle's campus and pickup/drop-off data,
     * then adds the trip to this list.
     *
     * @param trip the completed trip to archive
     */
    public void completeTrip(Trip trip) {
        Vehicle v = trip.getVehicle();
        Campus drop = trip.getBooking().getDropoff();

        // Ensure pickup is previous trip’s drop-off if exists
        Campus pickup = v.getCampus();
        if (!isEmpty()) {
            for (int i = size() - 1; i >= 0; i--) {
                Trip prev = get(i);
                if (prev.getVehicle().equals(v)) {
                    pickup = prev.getBooking().getDropoff();
                    break;
                }
            }
        }

        // Apply updates
        if (!v.getCampus().equals(drop))
            v.setCampus(drop);

        trip.setPickupCampus(pickup);
        add(trip);
    }

    /**
     * Returns the cost report grouped by department.
     * For each department, displays each trip's charge, surcharge,
     * total charge, and the department total.
     * Corresponds to the PC command.
     */
    public String printCharges() {
        if (isEmpty()) {
            return "No charge records available.\n";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("*List of charges ordered by department.\n");

        Department[] order = {
                Department.BUSINESS_ANALYTICS_AND_INFORMATION_TECHNOLOGY,
                Department.COMPUTER_SCIENCE,
                Department.ELECTRICAL_ENGINEERING,
                Department.INFORMATION_TECHNOLOGY_AND_INFORMATICS,
                Department.MATH
        };

        DecimalFormat df = new DecimalFormat("0.00");
        for (Department dept : order) {
            double total = 0;
            boolean printed = false;

            // Collect trips for this department
            List<Trip> deptTrips = new List<>();
            for (Trip trip : this) {
                if (trip.getEmployee().getDept() == dept) {
                    deptTrips.add(trip);
                }
            }

            // Sort department trips (descending by plate and end date)
            Sort.sort(deptTrips, (t1, t2) -> {
                int plateCmp = t2.getVehicle().getPlate().compareTo(t1.getVehicle().getPlate());
                if (plateCmp != 0) return plateCmp;
                return t2.getBooking().getEnd().compareTo(t1.getBooking().getEnd());
            });

            for (Trip trip : deptTrips) {
                if (!printed) {
                    sb.append("--").append(dept).append("--\n");
                    printed = true;
                }

                Vehicle v = trip.getVehicle();
                int miles = trip.getMileageUsed();
                double charge = v.charge(miles);
                double surcharge = v.surcharge(miles, trip.hasSurcharge());
                total += charge + surcharge;

                String surchargeText = surcharge > 0 ? "$" + df.format(surcharge) : "no";

                sb.append("\t").append(trip.toStringWithoutPickup()).append("\n");
                sb.append("\t\t[charge: $").append(df.format(charge))
                        .append("] [surcharge: ").append(surchargeText)
                        .append("] [total charge: $ ").append(df.format(charge + surcharge))
                        .append("]\n");
            }

            if (printed) {
                sb.append("  <*>Department total: $ ")
                        .append(new DecimalFormat("#,##0.00").format(total))
                        .append("\n");
            }
        }

        sb.append("*end of list.\n\n");
        return sb.toString();
    }
}