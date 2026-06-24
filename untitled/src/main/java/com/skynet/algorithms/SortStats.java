package com.skynet.algorithms;

public final class SortStats {

    private final String algorithmName;
    private final int    comparisons;
    private final int    swapsOrMoves; // swaps for QuickSort, array writes for MergeSort
    private final long   durationNanos;
    private final int    inputSize;

    public SortStats(String algorithmName,
                     int comparisons,
                     int swapsOrMoves,
                     long durationNanos,
                     int inputSize) {
        this.algorithmName = algorithmName;
        this.comparisons   = comparisons;
        this.swapsOrMoves  = swapsOrMoves;
        this.durationNanos = durationNanos;
        this.inputSize     = inputSize;
    }

    public String getAlgorithmName()  { return algorithmName; }
    public int    getComparisons()    { return comparisons; }
    public int    getSwapsOrMoves()   { return swapsOrMoves; }
    public long   getDurationNanos()  { return durationNanos; }
    public int    getInputSize()      { return inputSize; }

    @Override
    public String toString() {
        return String.format(
                "%-12s | n=%3d | comparisons=%5d | moves=%5d | time=%6d µs",
                algorithmName, inputSize, comparisons, swapsOrMoves,
                durationNanos / 1_000);
    }
}