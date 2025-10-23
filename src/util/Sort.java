package util;

/**
 * A utility class that provides sorting functionality for custom lists.
 *
 * Implements a simple, stable insertion sort algorithm using Comparators to determine order.
 * Used across the RU Fleet system to sort lists without relying on Java Collections.
 *
 * @author Kareena Doda, Kavya Bhalodia
 */


import java.util.Comparator;

public final class Sort {
    private Sort() {

    }
    /**
     * Sorts the given list in ascending order according to the specified comparator.
     * Implements a simple insertion sort algorithm.
     *
     * @param list the list to be sorted
     * @param cmp the comparator used to compare elements
     * @param <E> the type of elements in the list
     */
    public static <E> void sort(List<E> list, Comparator<E> cmp) {
        // Simple insertion sort over util.List
        for (int i = 1; i < list.size(); i++) {
            E key = list.get(i);
            int j = i - 1;
            while (j >= 0 && cmp.compare(list.get(j), key) > 0) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, key);
        }
    }
}
