package com.skynet.algorithms;

import com.skynet.application.exception.RouteNotFoundException;
import com.skynet.domain.Edge;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DijkstraTest {

    private static Map<String, List<Edge>> graph(String... nodes) {
        Map<String, List<Edge>> g = new HashMap<>();
        for (String n : nodes) g.put(n, new java.util.ArrayList<>());
        return g;
    }

    private static void addEdge(Map<String, List<Edge>> g, String from, String to, double w) {
        g.get(from).add(new Edge(from, to, w));
    }

    @Test
    void singleNode_sourceEqualsTarget() {
        Map<String, List<Edge>> g = graph("A");
        // A -> A (trivial path)
        ShortestPathResult result = Dijkstra.compute(g, "A", "A");
        assertEquals(0.0, result.getTotalWeight(), 1e-9);
        assertEquals(List.of("A"), result.getPath());
    }

    @Test
    void directEdge_returnsCorrectWeight() {
        Map<String, List<Edge>> g = graph("A", "B");
        addEdge(g, "A", "B", 100.0);
        ShortestPathResult r = Dijkstra.compute(g, "A", "B");
        assertEquals(100.0, r.getTotalWeight(), 1e-9);
        assertEquals(List.of("A", "B"), r.getPath());
    }

    @Test
    void multiHopPath_choosesLowestCost() {
        // A --(10)--> B --(5)--> C
        // A --(20)--> C
        // Shortest: A -> B -> C = 15
        Map<String, List<Edge>> g = graph("A", "B", "C");
        addEdge(g, "A", "B", 10);
        addEdge(g, "B", "C", 5);
        addEdge(g, "A", "C", 20);

        ShortestPathResult r = Dijkstra.compute(g, "A", "C");
        assertEquals(15.0, r.getTotalWeight(), 1e-9);
        assertEquals(List.of("A", "B", "C"), r.getPath());
    }

    @Test
    void noRoute_throwsRouteNotFoundException() {
        // A and B are disconnected
        Map<String, List<Edge>> g = graph("A", "B");
        // no edges added
        assertThrows(RouteNotFoundException.class,
                () -> Dijkstra.compute(g, "A", "B"));
    }

    @Test
    void cyclicGraph_doesNotInfiniteLoop() {
        // A <--> B <--> C <--> A (cycle), shortest A -> C
        Map<String, List<Edge>> g = graph("A", "B", "C");
        addEdge(g, "A", "B", 5);
        addEdge(g, "B", "C", 5);
        addEdge(g, "C", "A", 5);

        ShortestPathResult r = Dijkstra.compute(g, "A", "C");
        assertEquals(10.0, r.getTotalWeight(), 1e-9);
    }

    @Test
    void emptyGraph_throwsOnMissingSource() {
        Map<String, List<Edge>> g = graph("A");
        // "Z" not in graph — getOrDefault returns empty list, so Z unreachable
        // Actually "Z" key not in dist map, so result stays INF → throws
        assertThrows(Exception.class, () -> Dijkstra.compute(g, "A", "Z"));
    }

    @Test
    void largerGraph_correctShortestPath() {
        // Diamond: A->(1)->B->(1)->D, A->(5)->C->(1)->D  → A->B->D = 2
        Map<String, List<Edge>> g = graph("A", "B", "C", "D");
        addEdge(g, "A", "B", 1);
        addEdge(g, "B", "D", 1);
        addEdge(g, "A", "C", 5);
        addEdge(g, "C", "D", 1);

        ShortestPathResult r = Dijkstra.compute(g, "A", "D");
        assertEquals(2.0, r.getTotalWeight(), 1e-9);
        assertEquals(List.of("A", "B", "D"), r.getPath());
    }
}