package fleet;
import util.Date;
/**
 * The Utility class represents a utility-type vehicle in the RU Fleet.
 * It extends Vehicle and defines the mileage charge and variable surcharge
 * with a maximum cap specific to utility vehicles.
 *
 * @author Kareena Doda, Kavya Bhalodia
 */

public class Utility extends Vehicle {
    private static final double RATE = 1.99;
    private static final double SUR_RATE = 0.30;
    private static final double SUR_MAX = 35.99;
    /**
     * Constructs a Utility vehicle with the specified details.
     *
     * @param plate    the license plate of the vehicle
     * @param obtained the date the vehicle was obtained
     * @param make     the manufacturer of the vehicle
     * @param mileage  current odometer reading
     * @param campus   the campus where the vehicle is parked
     */
    public Utility(String plate, Date obtained, Make make, int mileage, Campus campus) {
        super(plate, obtained, make, mileage, campus);
    }
    /**
     * Calculates the base rental charge for this utility vehicle.
     * @param mileageUsed miles driven during the trip
     * @return the total base charge
     */
    @Override
    public double charge(int mileageUsed) {
        return mileageUsed * RATE;
    }

    /**
     * Calculates the inter-campus surcharge for this utility vehicle.
     * @param mileageUsed miles driven during the trip
     * @param surchargeApplies {@code true} if the trip qualifies for a surcharge
     * @return the surcharge amount, capped at $35.99
     */
    @Override
    public double surcharge(int mileageUsed, boolean surchargeApplies) {
        if (!surchargeApplies) return 0.0;
        double s = mileageUsed * SUR_RATE;
        return Math.min(s, SUR_MAX);
    }
}
