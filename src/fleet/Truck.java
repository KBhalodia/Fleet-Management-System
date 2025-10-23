package fleet;
import util.Date;
/**
 * The Truck class represents a truck-type vehicle in the RU Fleet.
 * It extends Vehicle and implements the per-mile charge and flat-rate
 * surcharge applied when vehicles are returned to a different campus.
 *
 * @author Kareena Doda, Kavya Bhalodia
 */

public class Truck extends Vehicle {
    private static final double RATE = 2.99;
    private static final double SUR_FLAT = 39.99;
    /**
     * Constructs a Truck object with the specified details.
     *
     * @param plate    the license plate of the truck
     * @param obtained the date the vehicle was obtained
     * @param make     the manufacturer of the truck
     * @param mileage  current odometer reading
     * @param campus   the campus where the vehicle is parked
     */
    public Truck(String plate, Date obtained, Make make, int mileage, Campus campus) {
        super(plate, obtained, make, mileage, campus);
    }

    /**
     * Calculates the base mileage charge for this truck.
     * @param mileageUsed miles driven during the trip
     * @return total charge based on mileage
     */
    @Override
    public double charge(int mileageUsed) {
        return mileageUsed * RATE;
    }
    /**
     * Calculates a flat-rate surcharge if the truck is returned to a
     * different campus.
     * @param mileageUsed miles driven during the trip (unused in flat-rate calculation)
     * @param surchargeApplies {@code true} if surcharge conditions are met
     * @return $39.99 if surcharge applies; otherwise 0.0
     */
    @Override
    public double surcharge(int mileageUsed, boolean surchargeApplies) {
        return surchargeApplies ? SUR_FLAT : 0.0;
    }
}
