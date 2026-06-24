package com.skynet.algorithms;

import com.skynet.domain.Flight;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class QuickSort {

    private QuickSort() { /* utility class */ }

    public static SortStats sort(List<Flight> flights, Comparator<Flight> comparator) {
        List<Flight> arr = flights; // sort in-place
        int[] counters = {0, 0};   // counters[0] = comparisons, counters[1] = swaps

        long start = System.nanoTime();
        quickSort(arr, 0, arr.size() - 1, comparator, counters);
        long elapsed = System.nanoTime() - start;

        return new SortStats("QuickSort", counters[0], counters[1], elapsed, flights.size());
    }

    // ------------------------------------------------------------------ //
    //  Core recursive implementation
    // ------------------------------------------------------------------ //

    private static void quickSort(List<Flight> arr, int lo, int hi,
                                  Comparator<Flight> cmp, int[] counters) {
        if (lo < hi) {
            int p = partition(arr, lo, hi, cmp, counters);
            quickSort(arr, lo, p - 1, cmp, counters);
            quickSort(arr, p + 1, hi, cmp, counters);
        }
    }

    private static int partition(List<Flight> arr, int lo, int hi,
                                 Comparator<Flight> cmp, int[] counters) {
        Flight pivot = arr.get(hi);
        int i = lo - 1; // boundary of elements <= pivot

        for (int j = lo; j < hi; j++) {
            counters[0]++; // comparison
            if (cmp.compare(arr.get(j), pivot) <= 0) {
                i++;
                swap(arr, i, j, counters);
            }
        }
        swap(arr, i + 1, hi, counters); // place pivot in final position
        return i + 1;
    }

    private static void swap(List<Flight> arr, int i, int j, int[] counters) {
        if (i != j) {
            Flight tmp = arr.get(i);
            arr.set(i, arr.get(j));
            arr.set(j, tmp);
            counters[1]++; // swap
        }
    }

    public static Object[] sortCopy(List<Flight> flights, Comparator<Flight> comparator) {
        List<Flight> copy = new ArrayList<>(flights);
        SortStats stats = sort(copy, comparator);
        return new Object[]{stats, copy};
    }
}