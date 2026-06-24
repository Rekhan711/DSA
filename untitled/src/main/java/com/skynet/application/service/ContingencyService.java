package com.skynet.application.service;

import com.skynet.algorithms.BacktrackingRouter;
import com.skynet.application.port.IGraph;
import com.skynet.domain.Airport;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.logging.Logger;

public class ContingencyService {

    private static final int DEFAULT_MAX_HOPS = 6;
    private static final Logger LOGGER = Logger.getLogger(ContingencyService.class.getName());

    private final IGraph    graph;
    private final Set<String> closedAirports = new HashSet<>();

    public ContingencyService(IGraph graph) {
        this.graph = Objects.requireNonNull(graph, "graph must not be null");
    }

    // ------------------------------------------------------------------ //
    //  Airport availability management
    // ------------------------------------------------------------------ //

    public void closeAirport(String airportCode) {
        Objects.requireNonNull(airportCode, "airportCode must not be null");
        if (!graph.containsAirport(airportCode)) {
            throw new IllegalArgumentException("Unknown airport: " + airportCode);
        }
        Airport airport = graph.getAirport(airportCode);
        airport.close();
        closedAirports.add(airportCode.toUpperCase());
        LOGGER.info(() -> "Airport " + airportCode.toUpperCase() + " marked CLOSED.");
    }

    public void openAirport(String airportCode) {
        Objects.requireNonNull(airportCode, "airportCode must not be null");
        Airport airport = graph.getAirport(airportCode);
        if (airport != null) airport.open();
        closedAirports.remove(airportCode.toUpperCase());
        LOGGER.info(() -> "Airport " + airportCode.toUpperCase() + " marked OPEN.");
    }

    public Set<String> getClosedAirports() {
        return java.util.Collections.unmodifiableSet(closedAirports);
    }

    // ------------------------------------------------------------------ //
    //  Alternative path finding
    // ------------------------------------------------------------------ //

    public List<List<String>> findAlternativePaths(String from, String to, int maxHops) {
        return BacktrackingRouter.findAllPaths(
                graph.getAdjacencyList(), closedAirports, from, to, maxHops);
    }

    public List<List<String>> findAlternativePaths(String from, String to) {
        return findAlternativePaths(from, to, DEFAULT_MAX_HOPS);
    }
}
