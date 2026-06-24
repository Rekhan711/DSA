package com.skynet.algorithms;

import com.skynet.domain.Flight;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MergeSortTest {

    private static final Comparator<Flight> BY_DEP = Comparator.comparing(Flight::getDepartureTime);
    private static final LocalDateTime BASE = LocalDateTime.of(2026, 1, 1, 0, 0);

    private static Flight flight(String id, int hourOffset) {
        return new Flight(id, "LHR", "JFK", BASE.plusHours(hourOffset),
                BASE.plusHours(hourOffset + 8), 100.0, 5000.0);
    }

    @Test
    void emptyList_noException() {
        List<Flight> list = new ArrayList<>();
        SortStats stats = MergeSort.sort(list, BY_DEP);
        assertTrue(list.isEmpty());
        assertEquals(0, stats.getComparisons());
    }

    @Test
    void singleElement_unchanged() {
        List<Flight> list = new ArrayList<>(List.of(flight("F1", 5)));
        MergeSort.sort(list, BY_DEP);
        assertEquals("F1", list.get(0).getFlightId());
    }

    @Test
    void reverseInput_correctlySorted() {
        List<Flight> list = new ArrayList<>(
                List.of(flight("F3", 3), flight("F2", 2), flight("F1", 1)));
        MergeSort.sort(list, BY_DEP);
        assertEquals("F1", list.get(0).getFlightId());
        assertEquals("F2", list.get(1).getFlightId());
        assertEquals("F3", list.get(2).getFlightId());
    }

    @Test
    void stability_sameKey_preservesRelativeOrder() {
        // Both flights depart at the same time — stable sort should preserve input order.
        LocalDateTime same = BASE.plusHours(5);
        Flight f1 = new Flight("FIRST",  "LHR", "JFK", same, same.plusHours(8), 100.0, 5000.0);
        Flight f2 = new Flight("SECOND", "LHR", "JFK", same, same.plusHours(8), 200.0, 5000.0);
        List<Flight> list = new ArrayList<>(List.of(f1, f2));
        MergeSort.sort(list, BY_DEP);
        // Both have equal departure; stable sort preserves FIRST before SECOND
        assertEquals("FIRST",  list.get(0).getFlightId());
        assertEquals("SECOND", list.get(1).getFlightId());
    }

    @Test
    void statsMovesAndComparisons_nonZero_forNonTrivialInput() {
        List<Flight> list = new ArrayList<>(
                List.of(flight("F5", 5), flight("F1", 1), flight("F3", 3)));
        SortStats stats = MergeSort.sort(list, BY_DEP);
        assertTrue(stats.getComparisons() > 0);
        assertTrue(stats.getSwapsOrMoves() > 0);
    }
}