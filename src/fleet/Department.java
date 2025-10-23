package fleet;

/**
 * The Department enum represents the departments
 * eligible for vehicle bookings in the RU fleet system.
 *
 * @author Kareena Doda, Kavya Bhalodia
 */
public enum Department {
    COMPUTER_SCIENCE,
    ELECTRICAL_ENGINEERING,
    INFORMATION_TECHNOLOGY_AND_INFORMATICS,
    MATH,
    BUSINESS_ANALYTICS_AND_INFORMATION_TECHNOLOGY;

    /**
     * Returns a user-friendly string for display.
     *
     * @return formatted department name
     */
    @Override
    public String toString() {
        switch (this) {
            case COMPUTER_SCIENCE:
                return "Computer Science";
            case ELECTRICAL_ENGINEERING:
                return "Electrical Engineering";
            case INFORMATION_TECHNOLOGY_AND_INFORMATICS:
                return "Information Technology and Informatics";
            case MATH:
                return "Mathematics";
            case BUSINESS_ANALYTICS_AND_INFORMATION_TECHNOLOGY:
                return "Business Analytics and Information Technology";
            default:
                return super.toString();
        }
    }

}
