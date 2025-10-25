import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import java.io.File;


import fleet.*;
import util.*;

public class Controller {

    //GUI Elements
    @FXML private TextArea outputArea;
    @FXML private TextField plateField, mileageField, makeField, dateField;
    @FXML private RadioButton sedanRadio, truckRadio, utilityRadio;

    // Reservation-related fields
    @FXML private TextField bookPlateField, beginDateField, endDateField, employeeField, dropoffField;

    private FileChooser fileChooser = new FileChooser();

    //Model Objects
    private Fleet fleet = new Fleet();
    private Reservation reservations = new Reservation();
    private TripList trips = new TripList();

    @FXML
    public void initialize() {
        ToggleGroup vehicleTypeGroup = new ToggleGroup();
        sedanRadio.setToggleGroup(vehicleTypeGroup);
        truckRadio.setToggleGroup(vehicleTypeGroup);
        utilityRadio.setToggleGroup(vehicleTypeGroup);
    }
    //FRONTEND COMMAND

    /** (L) Load Fleet */
    @FXML
    protected void onLoadFleet(ActionEvent event) {
        File file = fileChooser.showOpenDialog(null);
        if (file != null) {
            int count = fleet.load(file);
            outputArea.appendText(count + " vehicles loaded.\n");
        } else {
            outputArea.appendText("File load canceled.\n");
        }
    }

    /** (A) Add Vehicle */
    @FXML
    protected void onAddVehicle(ActionEvent event) {
        try {
            String plate = plateField.getText().trim();
            String makeStr = makeField.getText().trim().toUpperCase();
            String dateStr = dateField.getText().trim();
            String mileageStr = mileageField.getText().trim();

            // Check missing fields
            if (plate.isEmpty() || makeStr.isEmpty() || dateStr.isEmpty() || mileageStr.isEmpty()) {
                outputArea.appendText("Missing date tokens for adding a vehicle.\n");
                return;
            }

            // ---------- Validate plate ----------
            if (plate.length() != 6) {
                outputArea.appendText("license plate number must be exactly 6 characters.\n");
                return;
            }

            String firstFive = plate.substring(0, 5);
            char lastChar = plate.charAt(5);

            if (!firstFive.matches("\\d{5}")) {
                outputArea.appendText("first 5 characters must be numbers.\n");
                return;
            }

            if (lastChar != 'S' && lastChar != 'D' && lastChar != 'X') {
                outputArea.appendText("last character is not a valid vehicle type.\n");
                return;
            }

            //Validate make
            Make make;
            try {
                make = Make.valueOf(makeStr);
            } catch (IllegalArgumentException e) {
                outputArea.appendText(makeStr.toLowerCase() + " - invalid make.\n");
                return;
            }

            //Validate date
            Date obtained = Fleet.parseDate(dateStr);
            if (!obtained.isValid()) {
                outputArea.appendText(dateStr + " - invalid calendar date.\n");
                return;
            } else if (obtained.isFutureOrToday()) {
                System.out.println(dateStr + " - is today or a future date.");
                return;
            }

            //Validate mileage
            int mileage;
            try {
                mileage = Integer.parseInt(mileageStr);
                if (mileage <= 0 || mileage < 2800) {
                    System.out.println(mileage + " - invalid mileage.");
                    return;
                }
            } catch (NumberFormatException e) {
                outputArea.appendText("For input string: \"" + mileageStr + "\" - not a valid mileage.");
                return;
            }

            //default campus
            Campus campus = Campus.BUSCH; // default campus for new vehicles

            //vehicle type
            Vehicle vehicle = null;
            char type = plate.charAt(plate.length() - 1);
            switch (type) {
                case 'S':
                    vehicle = new Sedan(plate, obtained, make, mileage, campus);
                    break;
                case 'D':
                    vehicle = new Utility(plate, obtained, make, mileage, campus);
                    break;
                case 'X':
                    vehicle = new Truck(plate, obtained, make, mileage, campus);
                    break;
                default:
                    outputArea.appendText(plate + " - invalid vehicle type.\n");
                    return;
            }

            //Add vehicle
            String result = fleet.addVehicle(vehicle);
            outputArea.appendText(result + "\n");

        } catch (Exception e) {
            outputArea.appendText(e.getMessage() + "\n");
        }
    }


    /** (B) Book Vehicle (Add Reservation) */
    @FXML
    protected void onBookVehicle(ActionEvent event) {
        try {
            // ---------- Read input ----------
            String plate = bookPlateField.getText().trim();
            String beginStr = beginDateField.getText().trim();
            String endStr = endDateField.getText().trim();
            String empStr = employeeField.getText().trim();
            String dropoffStr = dropoffField.getText().trim();

            // ---------- Check for missing tokens ----------
            if (plate.isEmpty() || beginStr.isEmpty() || endStr.isEmpty()
                    || empStr.isEmpty() || dropoffStr.isEmpty()) {
                outputArea.appendText("Missing data tokens for booking a vehicle.\n");
                return;
            }

            //Parse dates
            Date begin = Fleet.parseDate(beginStr);
            Date end = Fleet.parseDate(endStr);

            //Validate begin date
            if (!begin.isValid()) {
                outputArea.appendText(begin + " - beginning date is not a valid calendar date.\n");
                return;
            }

            java.util.Calendar cal = java.util.Calendar.getInstance();
            Date today = new Date(
                    cal.get(java.util.Calendar.MONTH) + 1,
                    cal.get(java.util.Calendar.DAY_OF_MONTH),
                    cal.get(java.util.Calendar.YEAR)
            );

            if (begin.compareTo(today) < 0) {
                outputArea.appendText(begin + " - beginning date is not today or a future date.\n");
                return;
            }

            if (begin.monthsBetween(today) >= 3) {
                outputArea.appendText(begin + " - beginning date beyond 3 months.\n");
                return;
            }

            //Validate end date
            if (!end.isValid()) {
                outputArea.appendText(end + " - ending date is not a valid calendar date.\n");
                return;
            }

            if (end.compareTo(begin) < 0) {
                outputArea.appendText(end + " - ending date must be equal or after the beginning date " + begin + ".\n");
                return;
            }

            if (end.daysBetween(begin) >= 7) {
                outputArea.appendText(begin + " ~ " + end + " - duration more than a week.\n");
                return;
            }

            //Find vehicle
            Vehicle v = fleet.findVehicleByPlate(plate);
            if (v == null) {
                outputArea.appendText(plate + " is not in the fleet.\n");
                return;
            }

            //Check if vehicle already booked
            if (reservations.isVehicleBooked(v, begin, end)) {
                outputArea.appendText(v.getPlate() + " - booking with " + begin + " ~ " + end + " not available.\n");
                return;
            }

            //Validate drop-off campus
            Campus dropoff;
            try {
                dropoff = Campus.valueOf(dropoffStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                outputArea.appendText(dropoffStr + " - invalid location.\n");
                return;
            }

            //Validate employee
            Employee emp = null;
            for (Employee e : Employee.values()) {
                if (e.name().equalsIgnoreCase(empStr)) { emp = e; break; }
            }
            if (emp == null) {
                outputArea.appendText(empStr + " - not an eligible employee to book.\n");
                return;
            }

            //Employee conflict check
            if (reservations.hasEmployeeConflict(emp, begin, end)) {
                outputArea.appendText(emp.name() + " - has an existing booking conflicting with booking date "
                        + begin + " ~ " + end + "\n");
                return;
            }

            //Create and add booking
            Booking booking = new Booking(begin, end, v, emp, dropoff);
            String result = reservations.addBooking(booking);
            outputArea.appendText(result + "\n");

        } catch (Exception e) {
            outputArea.appendText("Missing data tokens for booking a vehicle.\n");
        }
    }

    /** (C) Cancel Booking */
    @FXML
    protected void onCancelBooking(ActionEvent event) {
        try {
            Date begin = Fleet.parseDate(beginDateField.getText().trim());
            Date end = Fleet.parseDate(endDateField.getText().trim());
            String plate = bookPlateField.getText().trim();

            Vehicle v = fleet.findVehicleByPlate(plate);
            if (v == null) {
                outputArea.appendText(plate + " - cannot find the vehicle in the fleet.\n");
                return;
            }

            Booking b = reservations.findBookingByVehicleAndEnd(v, end);
            if (b == null) {
                outputArea.appendText(plate + ":" + begin + " ~ " + end + " - cannot find the booking.\n");
            } else {
                reservations.remove(b);
                outputArea.appendText(plate + ":" + begin + " ~ " + end + " has been canceled.\n");
            }
        } catch (Exception e) {
            outputArea.appendText("Missing data tokens for canceling a booking.\n");
        }
    }

    /** (D) Delete Vehicle */
    @FXML
    protected void onDeleteVehicle(ActionEvent event) {
        String plate = plateField.getText().trim();
        if (plate.isEmpty()) {
            outputArea.appendText("Missing data tokens for removing a vehicle.\n");
            return;
        }

        Vehicle v = fleet.findVehicleByPlate(plate);
        if (v == null) {
            outputArea.appendText(plate + " is not in the fleet.\n");
            return;
        }
        if (reservations.hasBookingsForVehicle(v)) {
            outputArea.appendText(plate + " - has existing bookings; cannot be removed.\n");
            return;
        }
        fleet.remove(v);  // assumes Fleet inherits remove() from List
        outputArea.appendText(plate + " has been removed from the fleet.\n");
    }

    /** (R) Return Vehicle */
    @FXML
    protected void onReturnVehicle(ActionEvent event) {
        try {
            String plate = plateField.getText().trim();
            int mileage = Integer.parseInt(mileageField.getText().trim());

            Vehicle vehicle = fleet.findVehicleByPlate(plate);
            if (vehicle == null) {
                outputArea.appendText(plate + " not found in the fleet.\n");
                return;
            }

            Booking booking = reservations.findByVehicle(vehicle);
            if (booking == null) {
                outputArea.appendText(plate + " is not currently booked.\n");
                return;
            }

            // Create Trip with beginning and ending mileage
            Trip trip = new Trip(booking, vehicle.getMileage(), mileage);

            // Update records
            trips.completeTrip(trip);
            reservations.remove(booking);

            // Update vehicle’s mileage and location
            vehicle.setMileage(mileage);
            vehicle.setCampus(booking.getDropoff());

            outputArea.appendText("*Trip completed for " + plate +
                    " ending on " + booking.getEnd() + ".\n");

        } catch (NumberFormatException e) {
            outputArea.appendText("Invalid mileage.\n");
        } catch (Exception e) {
            outputArea.appendText("Error: " + e.getMessage() + "\n");
        }
    }

    /** (PF) Print Fleet */
    @FXML
    protected void onPrintFleet(ActionEvent event) {
        if (fleet.isEmpty()) {
            outputArea.appendText("There is no vehicle in the fleet.\n");
            return;
        }
        outputArea.appendText("*List of vehicles in the fleet, ordered by location/make/date obtained.\n");
        outputArea.appendText(fleet.printByCityMakeDate() + "\n");
        outputArea.appendText("*end of list.\n\n");
    }

    /** (PR) Print Reservations (city/license/date) */
    @FXML
    protected void onPrintReservations(ActionEvent event) {
        if (reservations.isEmpty()) {
            outputArea.appendText("There is no booking record.\n");
            return;
        }
        outputArea.appendText("*List of reservations ordered by location/license plate/beginning date.\n");
        outputArea.appendText(fleet.printByCityMakeDate() + "\n");
        outputArea.appendText("*end of list.\n\n");    }

    /** (PD) Print Reservations by Dept/Employee */
    @FXML
    protected void onPrintDept(ActionEvent event) {
        if (reservations.isEmpty()) {
            outputArea.appendText("There is no booking record.\n");
            return;
        }
        outputArea.appendText("*List of reservations ordered by department and employee.\n");
        outputArea.appendText(fleet.printByCityMakeDate() + "\n");
        outputArea.appendText("*end of list.\n\n");    }

    /** (PT) Print Trips */
    @FXML
    protected void onPrintTrips(ActionEvent event) {
        if (trips.isEmpty()) {
            outputArea.appendText("There is no completed trips.\n");
        } else {
            outputArea.appendText(trips.print() + "\n");
        }
    }

    /** (PC) Print Charges */
    @FXML
    protected void onPrintCharges(ActionEvent event) {
        if (trips.isEmpty()) {
            outputArea.appendText("There is no archived trips for the cost report.\n");
        } else {
            outputArea.appendText(trips.printCharges() + "\n");
        }
    }


    /** (Q) Quit */
    @FXML
    protected void onQuit(ActionEvent event) {
        outputArea.appendText("\nVehicle Management System is terminated.\n\n");
        System.exit(0);
    }
}
