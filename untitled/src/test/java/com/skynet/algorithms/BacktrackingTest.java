package com.skynet.algorithms;

import com.skynet.application.exception.RouteNotFoundException;
import com.skynet.domain.Edge;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class BacktrackingTest {

    private static Map<String, List<Edge>> graph(String... nodes) {
        Map<String, List<Edge>> g = new HashMap<>();
        for (String n : nodes) g.put(n, new ArrayList<>());
        return g;
    }

    private static void addEdge(Map<String, List<Edge>> g, String from, String to, double w) {
        g.get(from).add(new Edge(from, to, w));
    }

    @Test
    void directPath_found() {
        Map<String, List<Edge>> g = graph("A", "B");
        addEdge(g, "A", "B", 1);
        List<List<String>> paths = BacktrackingRouter.findAllPaths(g, Set.of(), "A", "B", 5);
        assertEquals(1, paths.size());
        assertEquals(List.of("A", "B"), paths.get(0));
    }

    @Test
    void multiplePaths_allFound() {
        // A->B->D and A->C->D
        Map<String, List<Edge>> g = graph("A", "B", "C", "D");
        addEdge(g, "A", "B", 1); addEdge(g, "B", "D", 1);
        addEdge(g, "A", "C", 1); addEdge(g, "C", "D", 1);
        List<List<String>> paths = BacktrackingRouter.findAllPaths(g, Set.of(), "A", "D", 5);
        assertEquals(2, paths.size());
    }

    @Test
    void closedAirport_pathAvoidsIt() {
        // A -> B -> D (direct)
        // A -> C -> D (alternative)
        // B is closed → only A->C->D remains
        Map<String, List<Edge>> g = graph("A", "B", "C", "D");
        addEdge(g, "A", "B", 1); addEdge(g, "B", "D", 1);
        addEdge(g, "A", "C", 1); addEdge(g, "C", "D", 1);

        List<List<String>> paths = BacktrackingRouter.findAllPaths(g, Set.of("B"), "A", "D", 5);
        assertEquals(1, paths.size());
        assertFalse(paths.get(0).contains("B"));
    }

    @Test
    void noValidPath_returnsEmptyList() {
        // A -> B only, looking for A -> C (C has no incoming edges from B)
        Map<String, List<Edge>> g = graph("A", "B", "C");
        addEdge(g, "A", "B", 1);
        List<List<String>> paths = BacktrackingRouter.findAllPaths(g, Set.of(), "A", "C", 5);
        assertTrue(paths.isEmpty());
    }

    @Test
    void closedSource_throwsRouteNotFoundException() {
        Map<String, List<Edge>> g = graph("A", "B");
        addEdge(g, "A", "B", 1);
        assertThrows(RouteNotFoundException.class,
                () -> BacktrackingRouter.findAllPaths(g, Set.of("A"), "A", "B", 5));
    }

    @Test
    void closedTarget_throwsRouteNotFoundException() {
        Map<String, List<Edge>> g = graph("A", "B");
        addEdge(g, "A", "B", 1);
        assertThrows(RouteNotFoundException.class,
                () -> BacktrackingRouter.findAllPaths(g, Set.of("B"), "A", "B", 5));
    }

    @Test
    void maxHopsLimit_preventsLongPaths() {
        // A->B->C->D — max 1 hop should find nothing (2 hops needed)
        Map<String, List<Edge>> g = graph("A", "B", "C", "D");
        addEdge(g, "A", "B", 1); addEdge(g, "B", "C", 1); addEdge(g, "C", "D", 1);
        List<List<String>> paths = BacktrackingRouter.findAllPaths(g, Set.of(), "A", "D", 1);
        assertTrue(paths.isEmpty());
    }

    @Test
    void cyclicGraph_noCyclesInPaths() {
        // A <-> B <-> C <-> A, find A->C
        Map<String, List<Edge>> g = graph("A", "B", "C");
        addEdge(g, "A", "B", 1); addEdge(g, "B", "A", 1);
        addEdge(g, "B", "C", 1); addEdge(g, "C", "B", 1);
        addEdge(g, "C", "A", 1); addEdge(g, "A", "C", 1);

        List<List<String>> paths = BacktrackingRouter.findAllPaths(g, Set.of(), "A", "C", 5);
        // Each path must be a simple path (no repeated nodes)
        for (List<String> path : paths) {
            assertEquals(path.size(), new HashSet<>(path).size(),
                    "Path contains repeated nodes (cycle): " + path);
        }
        assertFalse(paths.isEmpty());
    }
}