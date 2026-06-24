package com.skynet.algorithms;

import com.skynet.domain.Flight;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class SortHarness {

    private SortHarness() { /* utility class */ }

    @SuppressWarnings("unchecked")
    public static SortStats[] compare(List<Flight> flights, Comparator<Flight> comparator) {
        Object[] qsResult = QuickSort.sortCopy(flights, comparator);
        Object[] msResult = MergeSort.sortCopy(flights, comparator);

        SortStats qsStats = (SortStats) qsResult[0];
        SortStats msStats = (SortStats) msResult[0];

        printReport(qsStats, msStats);
        return new SortStats[]{qsStats, msStats};
    }

    private static void printReport(SortStats qs, SortStats ms) {
        System.out.println();
        System.out.println("=== Sorting Algorithm Comparison (n=" + qs.getInputSize() + ") ===");
        System.out.println("+-----------+-------------+--------+-------+----------+");
        System.out.println("| Algorithm | Comparisons | Moves  | Time  | n log n  |");
        System.out.println("+-----------+-------------+--------+-------+----------+");
        printRow(qs);
        printRow(ms);
        System.out.println("+-----------+-------------+--------+-------+----------+");
        int n = qs.getInputSize();
        double nlogn = n == 0 ? 0 : n * Math.log(n) / Math.log(2);
        System.out.printf("  n log n baseline for n=%d: %.1f%n%n", n, nlogn);
    }

    private static void printRow(SortStats s) {
        System.out.printf("| %-9s | %11d | %6d | %4dµs | %8.1f |%n",
                s.getAlgorithmName(),
                s.getComparisons(),
                s.getSwapsOrMoves(),
                s.getDurationNanos() / 1_000,
                s.getInputSize() == 0 ? 0.0
                        : s.getInputSize() * Math.log(s.getInputSize()) / Math.log(2));
    }
}