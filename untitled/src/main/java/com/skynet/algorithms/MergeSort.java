package com.skynet.algorithms;

import com.skynet.domain.Flight;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class MergeSort {

    private MergeSort() { /* utility class */ }

    public static SortStats sort(List<Flight> flights, Comparator<Flight> comparator) {
        int[] counters = {0, 0}; // [comparisons, moves]

        long start = System.nanoTime();
        List<Flight> sorted = mergeSort(new ArrayList<>(flights), comparator, counters);
        long elapsed = System.nanoTime() - start;

        // Write sorted result back into the original list
        for (int i = 0; i < flights.size(); i++) {
            flights.set(i, sorted.get(i));
        }

        return new SortStats("MergeSort", counters[0], counters[1], elapsed, flights.size());
    }

    // ------------------------------------------------------------------ //
    //  Core recursive implementation
    // ------------------------------------------------------------------ //

    private static List<Flight> mergeSort(List<Flight> arr,
                                          Comparator<Flight> cmp,
                                          int[] counters) {
        int n = arr.size();
        if (n <= 1) return arr; // base case

        int mid = n / 2;
        List<Flight> left  = mergeSort(new ArrayList<>(arr.subList(0, mid)),   cmp, counters);
        List<Flight> right = mergeSort(new ArrayList<>(arr.subList(mid, n)),   cmp, counters);

        return merge(left, right, cmp, counters);
    }

    private static List<Flight> merge(List<Flight> left,
                                      List<Flight> right,
                                      Comparator<Flight> cmp,
                                      int[] counters) {
        List<Flight> result = new ArrayList<>(left.size() + right.size());
        int i = 0, j = 0;

        while (i < left.size() && j < right.size()) {
            counters[0]++; // comparison
            if (cmp.compare(left.get(i), right.get(j)) <= 0) {
                result.add(left.get(i++));
            } else {
                result.add(right.get(j++));
            }
            counters[1]++; // move (write to result)
        }

        // Drain remaining elements (no comparisons needed)
        while (i < left.size())  { result.add(left.get(i++));   counters[1]++; }
        while (j < right.size()) { result.add(right.get(j++));  counters[1]++; }

        return result;
    }

    public static Object[] sortCopy(List<Flight> flights, Comparator<Flight> comparator) {
        List<Flight> copy = new ArrayList<>(flights);
        SortStats stats = sort(copy, comparator);
        return new Object[]{stats, copy};
    }
}