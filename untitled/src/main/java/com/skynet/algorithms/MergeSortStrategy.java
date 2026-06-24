package com.skynet.algorithms;

import com.skynet.domain.Flight;

import java.util.Comparator;
import java.util.List;

public class MergeSortStrategy implements FlightSortStrategy {

    @Override
    public SortStats sort(List<Flight> flights, Comparator<Flight> comparator) {
        return MergeSort.sort(flights, comparator);
    }
}
