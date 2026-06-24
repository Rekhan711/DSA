package com.skynet.application.service;

import com.skynet.algorithms.FlightSortStrategy;
import com.skynet.algorithms.MergeSortStrategy;
import com.skynet.algorithms.QuickSortStrategy;
import com.skynet.algorithms.SortHarness;
import com.skynet.algorithms.SortStats;
import com.skynet.domain.Flight;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class ScheduleAnalyticsService {

    private static final Comparator<Flight> BY_DEPARTURE =
            Comparator.comparing(Flight::getDepartureTime);

    private final FlightSortStrategy quickSortStrategy;
    private final FlightSortStrategy mergeSortStrategy;

    public ScheduleAnalyticsService() {
        this(new QuickSortStrategy(), new MergeSortStrategy());
    }

    public ScheduleAnalyticsService(
            FlightSortStrategy quickSortStrategy,
            FlightSortStrategy mergeSortStrategy) {
        this.quickSortStrategy = Objects.requireNonNull(
                quickSortStrategy, "quickSortStrategy must not be null");
        this.mergeSortStrategy = Objects.requireNonNull(
                mergeSortStrategy, "mergeSortStrategy must not be null");
    }

    public SortStats sortByDepartureQuickSort(List<Flight> flights) {
        Objects.requireNonNull(flights, "flights must not be null");
        return quickSortStrategy.sort(flights, BY_DEPARTURE);
    }

    public SortStats sortByDepartureMergeSort(List<Flight> flights) {
        Objects.requireNonNull(flights, "flights must not be null");
        return mergeSortStrategy.sort(flights, BY_DEPARTURE);
    }

    public SortStats[] compareAlgorithms(List<Flight> flights) {
        Objects.requireNonNull(flights, "flights must not be null");
        return SortHarness.compare(flights, BY_DEPARTURE);
    }

    public List<Flight> getSortedSchedule(List<Flight> flights) {
        List<Flight> copy = new ArrayList<>(flights);
        quickSortStrategy.sort(copy, BY_DEPARTURE);
        return copy;
    }
}
