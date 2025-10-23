package fleet;
import util.Date;
/**
 * The Sedan class represents a sedan-type vehicle in the RU Fleet.
 * It extends Vehicle and implements the specific charge and surcharge calculations
 * for sedans based on mileage and campus differences.
 *
 * @author Kareena Doda, Kavya Bhalodia
 */

public class Sedan extends Vehicle {
    private static final double RATE = 1.79;
    private static final double SUR_RATE = 0.25;
    private static final double SUR_MAX = 32.99;
    /**
     * Constructs a Sedan object with the specified details.
     *
     * @param plate    the license plate of the sedan
     * @param obtained the date the vehicle was obtained
     * @param make     the manufacturer of the sedan
     * @param mileage  current odometer reading
     * @param campus   the campus where the vehicle is parked
     */
    public Sedan(String plate, Date obtained, Make make, int mileage, Campus campus) {
        super(plate, obtained, make, mileage, campus);
    }
    /**
     * Calculates the base rental charge for this sedan.
     * @param mileageUsed miles driven during the trip
     * @return the total charge amount
     */
    @Override
    public double charge(int mileageUsed) {
        return mileageUsed * RATE;
    }

    /**
     * Calculates the surcharge for inter-campus usage.
     * @param mileageUsed miles driven during the trip
     * @param surchargeApplies true if surcharge conditions are met
     * @return the surcharge amount, capped at $32.99
     */
    @Override
    public double surcharge(int mileageUsed, boolean surchargeApplies) {
        if (!surchargeApplies) return 0.0;
        double s = mileageUsed * SUR_RATE;
        return Math.min(s, SUR_MAX);
    }
}
