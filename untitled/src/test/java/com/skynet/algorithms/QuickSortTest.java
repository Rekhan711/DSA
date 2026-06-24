package com.skynet.algorithms;

import com.skynet.domain.Flight;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class QuickSortTest {

    private static final Comparator<Flight> BY_DEP = Comparator.comparing(Flight::getDepartureTime);
    private static final LocalDateTime BASE = LocalDateTime.of(2026, 1, 1, 0, 0);

    private static Flight flight(String id, int hourOffset) {
        return new Flight(id, "LHR", "JFK", BASE.plusHours(hourOffset),
                BASE.plusHours(hourOffset + 8), 100.0, 5000.0);
    }

    @Test
    void emptyList_noException() {
        List<Flight> list = new ArrayList<>();
        SortStats stats = QuickSort.sort(list, BY_DEP);
        assertTrue(list.isEmpty());
        assertEquals(0, stats.getComparisons());
    }

    @Test
    void singleElement_unchanged() {
        List<Flight> list = new ArrayList<>(List.of(flight("F1", 5)));
        QuickSort.sort(list, BY_DEP);
        assertEquals("F1", list.get(0).getFlightId());
    }

    @Test
    void alreadySorted_remainsCorrect() {
        List<Flight> list = new ArrayList<>(
                List.of(flight("F1", 1), flight("F2", 2), flight("F3", 3)));
        QuickSort.sort(list, BY_DEP);
        assertEquals(List.of("F1", "F2", "F3"),
                list.stream().map(Flight::getFlightId).toList());
    }

    @Test
    void reverseSorted_correctlySorted() {
        List<Flight> list = new ArrayList<>(
                List.of(flight("F3", 3), flight("F2", 2), flight("F1", 1)));
        QuickSort.sort(list, BY_DEP);
        assertEquals(List.of("F1", "F2", "F3"),
                list.stream().map(Flight::getFlightId).toList());
    }

    @Test
    void statsComparisonsArePositive_forNonTrivialInput() {
        List<Flight> list = new ArrayList<>(
                List.of(flight("F5", 5), flight("F2", 2), flight("F8", 8),
                        flight("F1", 1), flight("F4", 4)));
        SortStats stats = QuickSort.sort(list, BY_DEP);
        assertTrue(stats.getComparisons() > 0);
        // Verify sorted order
        for (int i = 0; i < list.size() - 1; i++) {
            assertTrue(list.get(i).getDepartureTime().isBefore(list.get(i+1).getDepartureTime())
                    || list.get(i).getDepartureTime().equals(list.get(i+1).getDepartureTime()));
        }
    }
}