import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import java.io.File;

import fleet.*;   // import model classes
import util.*;   // import Date, Sort, List, etc.

/**
 * Controller for the Fleet Management System GUI.
 * Handles button clicks and user input.
 * Connects the View (FXML) to the backend model.
 */
public class Controller {

    // ================== GUI Elements ==================
    @FXML private TextArea outputArea;
    @FXML private TextField plateField, mileageField, makeField, dateField;
    @FXML private RadioButton sedanRadio, truckRadio, utilityRadio;
    private FileChooser fileChooser = new FileChooser();

    // ================== Model Objects ==================
    private Fleet fleet = new Fleet();
    private Reservation reservations = new Reservation();
    private TripList trips = new TripList();

    // ===================================================

    /** This method runs automatically after FXML loads */
    @FXML
    public void initialize() {
        // Create one shared ToggleGroup for all vehicle-type radios
        ToggleGroup vehicleTypeGroup = new ToggleGroup();
        sedanRadio.setToggleGroup(vehicleTypeGroup);
        truckRadio.setToggleGroup(vehicleTypeGroup);
        utilityRadio.setToggleGroup(vehicleTypeGroup);
    }

    /** Called when “Load Fleet” button is clicked */
    @FXML
    protected void onLoadFleet(ActionEvent event) {
        File file = fileChooser.showOpenDialog(null);
        if (file != null) {
            outputArea.appendText("Loaded file: " + file.getName() + "\n");
            // (Optional) later: implement actual file-reading logic here.
        } else {
            outputArea.appendText("File load canceled.\n");
        }
    }

    /** Called when “Add Vehicle” button is clicked */
    @FXML
    protected void onAddVehicle(ActionEvent event) {
        try {
            String plate = plateField.getText().trim();
            String makeStr = makeField.getText().trim().toUpperCase();
            String dateStr = dateField.getText().trim();
            int mileage = Integer.parseInt(mileageField.getText().trim());

            if (plate.isEmpty() || makeStr.isEmpty() || dateStr.isEmpty()) {
                outputArea.appendText("Please fill in all fields.\n");
                return;
            }

            Make make = Make.valueOf(makeStr);  // convert string to enum
            Date obtained = Fleet.parseDate(dateStr);
            Campus campus = Campus.BUSCH; // default — later you could make this user-selectable

            Vehicle vehicle;
            if (sedanRadio.isSelected()) {
                vehicle = new Sedan(plate, obtained, make, mileage, campus);
            } else if (truckRadio.isSelected()) {
                vehicle = new Truck(plate, obtained, make, mileage, campus);
            } else if (utilityRadio.isSelected()) {
                vehicle = new Utility(plate, obtained, make, mileage, campus);
            } else {
                outputArea.appendText("Please select a vehicle type.\n");
                return;
            }

            // Call your Fleet method that returns a message string
            String result = fleet.addVehicle(vehicle);
            outputArea.appendText(result + "\n");

        } catch (IllegalArgumentException e) {
            outputArea.appendText( e.getMessage() + "\n");
        } catch (Exception e) {
            outputArea.appendText("Error adding vehicle: " + e.getMessage() + "\n");
        }
    }

    /** Called when “Print Fleet” button is clicked */
    @FXML
    protected void onPrintFleet(ActionEvent event) {
        outputArea.appendText(fleet.printByCityMakeDate() + "\n");
    }

    /** Called when “Print Reservations” button is clicked */
    @FXML
    protected void onPrintReservations(ActionEvent event) {
        outputArea.appendText(reservations.printByDeptAndEmployee() + "\n");
    }

    /** Called when “Print Trips” button is clicked */
    @FXML
    protected void onPrintTrips(ActionEvent event) {
        outputArea.appendText(trips.print() + "\n");
    }

    /** Called when “Print Charges” button is clicked */
    @FXML
    protected void onPrintCharges(ActionEvent event) {
        outputArea.appendText(trips.printCharges() + "\n");
    }

    // ===================================================

    /** Helper: converts "MM/DD/YYYY" into a Date object */
    private Date parseDate(String input) {
        try {
            String[] parts = input.split("/");
            int month = Integer.parseInt(parts[0]);
            int day = Integer.parseInt(parts[1]);
            int year = Integer.parseInt(parts[2]);
            return new Date(month, day, year);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid date format. Use MM/DD/YYYY.");
        }
    }
}
