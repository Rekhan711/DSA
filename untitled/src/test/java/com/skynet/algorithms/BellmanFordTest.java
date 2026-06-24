package com.skynet.algorithms;

import com.skynet.application.exception.RouteNotFoundException;
import com.skynet.domain.Edge;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BellmanFordTest {

    private static Map<String, List<Edge>> graph(String... nodes) {
        Map<String, List<Edge>> g = new HashMap<>();
        for (String n : nodes) g.put(n, new java.util.ArrayList<>());
        return g;
    }

    private static void addEdge(Map<String, List<Edge>> g, String from, String to, double w) {
        g.get(from).add(new Edge(from, to, w));
    }

    @Test
    void directEdge_correctWeight() {
        Map<String, List<Edge>> g = graph("A", "B");
        addEdge(g, "A", "B", 200.0);
        ShortestPathResult r = BellmanFord.compute(g, "A", "B");
        assertEquals(200.0, r.getTotalWeight(), 1e-9);
    }

    @Test
    void multiHop_choosesMinPath() {
        Map<String, List<Edge>> g = graph("A", "B", "C");
        addEdge(g, "A", "B", 10);
        addEdge(g, "B", "C", 5);
        addEdge(g, "A", "C", 20);
        ShortestPathResult r = BellmanFord.compute(g, "A", "C");
        assertEquals(15.0, r.getTotalWeight(), 1e-9);
    }

    @Test
    void noRoute_throwsRouteNotFoundException() {
        Map<String, List<Edge>> g = graph("A", "B");
        assertThrows(RouteNotFoundException.class, () -> BellmanFord.compute(g, "A", "B"));
    }

    @Test
    void matchesDijkstraOnPositiveWeights() {
        // Results must agree with Dijkstra for non-negative weight graphs
        Map<String, List<Edge>> g = graph("A", "B", "C", "D");
        addEdge(g, "A", "B", 3);
        addEdge(g, "A", "C", 10);
        addEdge(g, "B", "C", 4);
        addEdge(g, "C", "D", 2);
        addEdge(g, "B", "D", 15);

        ShortestPathResult dj = Dijkstra.compute(g, "A", "D");
        ShortestPathResult bf = BellmanFord.compute(g, "A", "D");
        assertEquals(dj.getTotalWeight(), bf.getTotalWeight(), 1e-9);
    }

    @Test
    void singleNode_zeroDistance() {
        Map<String, List<Edge>> g = graph("X");
        ShortestPathResult r = BellmanFord.compute(g, "X", "X");
        assertEquals(0.0, r.getTotalWeight(), 1e-9);
    }
}