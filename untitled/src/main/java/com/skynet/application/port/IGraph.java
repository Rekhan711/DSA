package com.skynet.application.port;

import com.skynet.domain.Airport;
import com.skynet.domain.Edge;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface IGraph {

    void addAirport(Airport airport);

    void addEdge(String fromCode, String toCode, double weight);

    List<Edge> getNeighbors(String airportCode);

    Set<String> getAllAirportCodes();

    Airport getAirport(String code);

    boolean containsAirport(String code);

    Map<String, List<Edge>> getAdjacencyList();

    List<Edge> getAllEdges();

    int airportCount();

    int edgeCount();
}