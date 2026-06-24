package com.skynet.infrastructure;

import com.skynet.domain.Airport;
import com.skynet.domain.Edge;
import com.skynet.infrastructure.adapter.FlightGraphAdapter;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class FlightGraphAdapterTest {

    @Test
    void addEdge_normalizesLowercaseAirportCodes() {
        FlightGraphAdapter graph = new FlightGraphAdapter();
        graph.addAirport(new Airport("LHR", "London Heathrow", "London", "UK"));
        graph.addAirport(new Airport("JFK", "John F. Kennedy", "New York", "USA"));

        graph.addEdge("lhr", "jfk", 100);

        assertEquals(List.of(new Edge("LHR", "JFK", 100)), graph.getNeighbors("LHR"));
    }

    @Test
    void adjacencyList_isDeepUnmodifiable() {
        FlightGraphAdapter graph = new FlightGraphAdapter();
        graph.addAirport(new Airport("LHR", "London Heathrow", "London", "UK"));
        graph.addAirport(new Airport("JFK", "John F. Kennedy", "New York", "USA"));
        graph.addEdge("LHR", "JFK", 100);

        Map<String, List<Edge>> adjacency = graph.getAdjacencyList();

        assertThrows(UnsupportedOperationException.class,
                () -> adjacency.get("LHR").add(new Edge("LHR", "JFK", 200)));
    }
}
