package com.skynet.infrastructure.adapter;

import com.skynet.application.port.IGraph;
import com.skynet.domain.Airport;
import com.skynet.domain.Edge;

import java.util.*;

public class FlightGraphAdapter implements IGraph {

    /*
     * Why HashMap here?
     * - Airport lookup by IATA code is O(1) average with a HashMap.
     * - A TreeMap would give O(log n) per lookup with no benefit here;
     *   we never need airports in sorted-code order at the graph level.
     */
    private final Map<String, Airport>    airports  = new HashMap<>();
    private final Map<String, List<Edge>> adjacency = new HashMap<>();

    @Override
    public void addAirport(Airport airport) {
        Objects.requireNonNull(airport, "airport must not be null");
        if (airports.containsKey(airport.getCode())) {
            throw new IllegalArgumentException(
                    "Airport already in graph: " + airport.getCode());
        }
        airports.put(airport.getCode(), airport);
        adjacency.put(airport.getCode(), new ArrayList<>());
    }

    @Override
    public void addEdge(String fromCode, String toCode, double weight) {
        String from = normalizeKnownCode(fromCode, "fromCode");
        String to = normalizeKnownCode(toCode, "toCode");
        adjacency.get(from).add(new Edge(from, to, weight));
    }

    @Override
    public List<Edge> getNeighbors(String airportCode) {
        String code = normalizeKnownCode(airportCode, "airportCode");
        return Collections.unmodifiableList(adjacency.get(code));
    }

    @Override
    public Set<String> getAllAirportCodes() {
        return Collections.unmodifiableSet(airports.keySet());
    }

    @Override
    public Airport getAirport(String code) {
        return code == null ? null : airports.get(code.toUpperCase());
    }

    @Override
    public boolean containsAirport(String code) {
        return code != null && airports.containsKey(code.toUpperCase());
    }

    @Override
    public Map<String, List<Edge>> getAdjacencyList() {
        Map<String, List<Edge>> copy = new HashMap<>();
        for (Map.Entry<String, List<Edge>> entry : adjacency.entrySet()) {
            copy.put(entry.getKey(), List.copyOf(entry.getValue()));
        }
        return Collections.unmodifiableMap(copy);
    }

    @Override
    public List<Edge> getAllEdges() {
        List<Edge> all = new ArrayList<>();
        for (List<Edge> edges : adjacency.values()) {
            all.addAll(edges);
        }
        return Collections.unmodifiableList(all);
    }

    @Override
    public int airportCount() { return airports.size(); }

    @Override
    public int edgeCount() {
        return adjacency.values().stream().mapToInt(List::size).sum();
    }

    // ------------------------------------------------------------------ //
    //  Internal helpers
    // ------------------------------------------------------------------ //

    private String normalizeKnownCode(String code, String paramName) {
        if (code == null) {
            throw new IllegalArgumentException(paramName + " must not be null");
        }
        String normalized = code.toUpperCase();
        if (!airports.containsKey(normalized)) {
            throw new IllegalArgumentException(
                    paramName + " '" + code + "' is not a known airport code");
        }
        return normalized;
    }
}
