package fleet;

/**
 * The Campus enum defines Rutgers campuses and their associated cities.
 * Camden → Camden, Newark → Newark, Busch/Livingston/Cook → New Brunswick.
 *
 * @author Kareena Doda and Kavya Bhalodia
 */
public enum Campus {
    BUSCH("New Brunswick"),
    LIVINGSTON("New Brunswick"),
    COOK("New Brunswick"),
    NEWARK("Newark"),
    CAMDEN("Camden");

    private final String city;

    Campus(String city) {
        this.city = city;
    }
    /**
     * Returns the city associated with this campus.
     * @return the campus's city name
     */
    public String getCity() {
        return city;
    }

    /**
     * Converts a string to its matching Campus constant,
     * ignoring case. Example: "busch" → BUSCH.
     *
     * @param s the string to convert
     * @return the matching Campus constant
     * @throws IllegalArgumentException if no match is found
     */
    public static Campus fromStringStrict(String s) {
        return Campus.valueOf(s.toUpperCase());
    }
}
