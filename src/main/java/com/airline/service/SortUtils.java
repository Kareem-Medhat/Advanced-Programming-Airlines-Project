package com.airline.service;

import java.util.Arrays;
import java.util.Comparator;

/**
 * Generic sorting utility wrapping {@link java.util.Arrays#sort} as taught in Chapter 13.
 */
public final class SortUtils {
    private SortUtils() {
        // Utility class
    }

    /**
     * Sorts an array of {@link Comparable} items in natural ascending order using
     * {@link Arrays#sort(Object[])}.
     *
     * @param array non-null array to sort in place
     * @param <T>   element type implementing {@code Comparable<T>}
     */
    public static <T extends Comparable<T>> void genericSort(T[] array) {
        if (array == null) {
            throw new IllegalArgumentException("Array to sort cannot be null.");
        }
        Arrays.sort(array);
    }

    /**
     * Sorts an array using a caller-supplied {@link Comparator} via
     * {@link Arrays#sort(Object[], Comparator)}.
     *
     * @param array      non-null array to sort in place
     * @param comparator comparator defining the desired ordering
     * @param <T>        element type
     */
    public static <T> void genericSort(T[] array, Comparator<? super T> comparator) {
        if (array == null) {
            throw new IllegalArgumentException("Array to sort cannot be null.");
        }
        if (comparator == null) {
            throw new IllegalArgumentException("Comparator cannot be null.");
        }
        Arrays.sort(array, comparator);
    }
}
