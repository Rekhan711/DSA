package com.skynet.algorithms;

import com.skynet.domain.Flight;

import java.util.Comparator;
import java.util.List;

public interface FlightSortStrategy {

    SortStats sort(List<Flight> flights, Comparator<Flight> comparator);
}
