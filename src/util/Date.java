
package util;

import java.util.Calendar;

/**
 * The Date class represents a calendar date with year, month, and day.
 * It provides validation of dates, leap year calculation, comparison,
 * and equality checks.
 *
 * @author Kareena Doda, Kavya Bhalodia
 */
public class Date implements Comparable<Date> {

    // Constants
    private static final int MIN_YEAR = 1900;               // Smallest valid year according to coding standard CS file
    public static final int QUADRENNIAL = 4;               // Leap year rule
    public static final int CENTENNIAL = 100;              // Leap year rule
    public static final int QUATERCENTENNIAL = 400;        // Leap year rule

    // Days per month (non-leap year, index 1–12)
    private static final int[] DAYS_IN_MONTH =
            { 0, 31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31 };

    // Instance variables
    private int year;
    private int month;
    private int day;

    /**
     * Constructs a Date object with the specified month, day, and year.
     *
     * @param month month (1–12)
     * @param day   day (1–31, depending on month/year)
     * @param year  year (>= MIN_YEAR)
     */
    public Date(int month, int day, int year) {
        this.month = month;
        this.day = day;
        this.year = year;
    }

    /**
     * Determines if the date is valid according to the Gregorian calendar.
     *
     * @return true if the date is valid, false otherwise
     */
    public boolean isValid() {
        // Year must be positive
        if (year <= 0) return false;

        // Month must be 1–12
        if (month < 1 || month > 12) return false;

        // Day limits for each month
        int[] daysInMonth = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};

        // Leap-year adjustment
        if (isLeapYear() && month == 2)
            daysInMonth[1] = 29;

        // Day must be in range
        if (day < 1 || day > daysInMonth[month - 1]) return false;

        return true;
    }

    /**
     * Determines if the year of this date is a leap year.
     *
     * @return true if the year is a leap year; false otherwise
     */
    private boolean isLeapYear() {
        return (year % QUADRENNIAL == 0 && year % CENTENNIAL != 0) || (year % QUATERCENTENNIAL == 0);
    }

    /**
     * Compares this date with another date.
     *
     * @param other the other Date object to compare to
     * @return a negative integer if this date is earlier,
     *         zero if equal, or a positive integer if later
     */
    @Override
    public int compareTo(Date other) {
        if (this.year != other.year)
            return this.year - other.year;
        if (this.month != other.month)
            return this.month - other.month;
        return this.day - other.day;
    }

    /**
     * Checks if this date is equal to another object.
     *
     * @param obj the object to compare with
     * @return true if obj is a Date with the same year, month, and day
     */
    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Date)) {
            return false;
        }
        Date other = (Date) obj;
        return this.year == other.year && this.month == other.month && this.day == other.day;
    }

    /**
     * Returns a string representation of the date in the format MM/DD/YYYY.
     *
     * @return a string representation of this date
     */
    @Override
    public String toString() {
        return month + "/" + day + "/" + year;
    }

    /**
     * Optional helper — true if this date is today or in the future.
     * Used for command validation in Frontend.
     *
     * @return true if this date is today or in the future, false otherwise
     */
    public boolean isFutureOrToday() {
        Calendar today = Calendar.getInstance();
        int currentYear = today.get(Calendar.YEAR);
        int currentMonth = today.get(Calendar.MONTH) + 1; // Calendar months are 0-based
        int currentDay = today.get(Calendar.DAY_OF_MONTH);

        // Compare this date to today
        if (this.year > currentYear) {
            return true;
        } else if (this.year == currentYear) {
            if (this.month > currentMonth) {
                return true;
            } else if (this.month == currentMonth && this.day >= currentDay) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if this date is in the future (not including today).
     *
     * @return true if this date is after today, false otherwise
     */
    public boolean isFutureDate() {
        Calendar today = Calendar.getInstance();
        Date curr = new Date(
                today.get(Calendar.MONTH) + 1,
                today.get(Calendar.DAY_OF_MONTH),
                today.get(Calendar.YEAR)
        );
        return this.compareTo(curr) > 0;
    }

    /**
     * Checks if this date is beyond 3 months from today.
     *
     * @return true if this date is more than 3 months from today, false otherwise
     */
    public boolean isBeyondThreeMonths() {
        Calendar today = Calendar.getInstance();
        Calendar date = Calendar.getInstance();
        date.set(year, month - 1, day);
        today.add(Calendar.MONTH, 3);
        return date.after(today);
    }

    /**
     * Calculates the number of days between this date and another date.
     *
     * @param other the other date
     * @return the absolute number of days between the two dates
     */
    public int daysBetween(Date other) {
        Calendar c1 = Calendar.getInstance();
        c1.set(this.year, this.month - 1, this.day);
        Calendar c2 = Calendar.getInstance();
        c2.set(other.year, other.month - 1, other.day);
        long diff = Math.abs(c1.getTimeInMillis() - c2.getTimeInMillis());
        return (int) (diff / (1000 * 60 * 60 * 24));
    }

    /**
     * Calculates the number of months between this date and another date.
     *
     * @param other the other date
     * @return the absolute number of months between the two dates
     */
    public int monthsBetween(Date other) {
        // Calculate difference in years and months
        int yearDiff = this.year - other.year;
        int monthDiff = this.month - other.month;
        int totalMonths = yearDiff * 12 + monthDiff;

        // Adjust for day of month
        // If this date's day is before other's day, we haven't completed a full month
        if (totalMonths > 0 && this.day < other.day) {
            totalMonths--;
        } else if (totalMonths < 0 && this.day > other.day) {
            totalMonths++;
        }

        return Math.abs(totalMonths);
    }

    // Getters (useful for future comparisons)
    public int getYear() { return year; }
    public int getMonth() { return month; }
    public int getDay() { return day; }

}