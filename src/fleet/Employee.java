package fleet;

/**
 * The Employee enum represents the employees eligible
 * to book vehicles in the RU fleet system. Each employee
 * is associated with a department.
 *
 * @author Kareena Doda, Kavya Bhalodia
 */
public enum Employee {

    PATEL(Department.COMPUTER_SCIENCE),
    LIM(Department.ELECTRICAL_ENGINEERING),
    ZIMNES(Department.COMPUTER_SCIENCE),
    HARPER(Department.ELECTRICAL_ENGINEERING),
    KAUR(Department.INFORMATION_TECHNOLOGY_AND_INFORMATICS),
    TAYLOR(Department.MATH),
    RAMESH(Department.MATH),
    CERAVOLO(Department.BUSINESS_ANALYTICS_AND_INFORMATION_TECHNOLOGY);

    // Instance variable
    private Department dept; // department of the employee

    /**
     * Returns the department this employee belongs to.
     * @return the employee's department
     */
    public Department getDept() {
        return dept;
    }

    /**
     * Constructs an Employee with an associated department.
     *
     * @param dept the department of the employee
     */
    Employee(Department dept) {
        this.dept = dept;
    }

    /**
     * Converts a string to the matching Employee constant,
     * ignoring case. Returns {@code null} if not found.
     *
     * @param name the employee name to look up
     * @return the matching Employee, or {@code null} if none exists
     */
    public static Employee fromString(String name) {
        for (Employee e : Employee.values()) {
            if (e.name().equalsIgnoreCase(name))
                return e;
        }
        return null;
    }

}
