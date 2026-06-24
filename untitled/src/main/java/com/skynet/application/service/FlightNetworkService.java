package com.skynet.application.service;

import com.skynet.algorithms.BellmanFordRoutingAlgorithm;
import com.skynet.algorithms.DijkstraRoutingAlgorithm;
import com.skynet.algorithms.Kruskal;
import com.skynet.algorithms.RoutingAlgorithm;
import com.skynet.algorithms.ShortestPathResult;
import com.skynet.application.port.IGraph;
import com.skynet.domain.Airport;
import com.skynet.domain.Edge;
import com.skynet.domain.Flight;

import java.util.List;
import java.util.Objects;

public class FlightNetworkService {

    private final IGraph graph;
    private final RoutingAlgorithm primaryRoutingAlgorithm;
    private final RoutingAlgorithm fallbackRoutingAlgorithm;

    public FlightNetworkService(IGraph graph) {
        this.graph = Objects.requireNonNull(graph, "graph must not be null");
        this.primaryRoutingAlgorithm = new DijkstraRoutingAlgorithm();
        this.fallbackRoutingAlgorithm = new BellmanFordRoutingAlgorithm();
    }

    public FlightNetworkService(
            IGraph graph,
            RoutingAlgorithm primaryRoutingAlgorithm,
            RoutingAlgorithm fallbackRoutingAlgorithm) {
        this.graph = Objects.requireNonNull(graph, "graph must not be null");
        this.primaryRoutingAlgorithm = Objects.requireNonNull(
                primaryRoutingAlgorithm, "primaryRoutingAlgorithm must not be null");
        this.fallbackRoutingAlgorithm = Objects.requireNonNull(
                fallbackRoutingAlgorithm, "fallbackRoutingAlgorithm must not be null");
    }

    // ------------------------------------------------------------------ //
    //  Mutation
    // ------------------------------------------------------------------ //

    public void addAirport(Airport airport) {
        graph.addAirport(airport);
    }

    public void addFlight(Flight flight) {
        Objects.requireNonNull(flight, "flight must not be null");
        graph.addEdge(flight.getOrigin(), flight.getDestination(), flight.getCost());
    }

    public void addFlightByDistance(Flight flight) {
        Objects.requireNonNull(flight, "flight must not be null");
        graph.addEdge(flight.getOrigin(), flight.getDestination(), flight.getDistanceKm());
    }

    // ------------------------------------------------------------------ //
    //  Queries
    // ------------------------------------------------------------------ //

    public ShortestPathResult findCheapestRoute(String from, String to) {
        return primaryRoutingAlgorithm.compute(graph.getAdjacencyList(), from, to);
    }

    public ShortestPathResult findCheapestRouteBellmanFord(String from, String to) {
        return fallbackRoutingAlgorithm.compute(graph.getAdjacencyList(), from, to);
    }

    public List<Edge> computeBackupNetwork() {
        return Kruskal.computeMST(graph.getAllEdges(), graph.getAllAirportCodes());
    }

    public IGraph getGraph() { return graph; }
}
