package com.skynet.algorithms;

import com.skynet.domain.Edge;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class KruskalTest {

    @Test
    void mst_simpleTriangle() {
        // A-B=1, B-C=2, A-C=5  → MST: A-B + B-C = 3
        List<Edge> edges = List.of(
                new Edge("A", "B", 1),
                new Edge("B", "C", 2),
                new Edge("A", "C", 5)
        );
        List<Edge> mst = Kruskal.computeMST(edges, Set.of("A", "B", "C"));
        assertEquals(2, mst.size());
        double totalWeight = mst.stream().mapToDouble(Edge::weight).sum();
        assertEquals(3.0, totalWeight, 1e-9);
    }

    @Test
    void mst_hasVMinus1Edges() {
        // 4 nodes → MST has exactly 3 edges
        List<Edge> edges = List.of(
                new Edge("A", "B", 10), new Edge("B", "A", 10),
                new Edge("B", "C", 20), new Edge("C", "B", 20),
                new Edge("C", "D", 5),  new Edge("D", "C", 5),
                new Edge("A", "D", 15), new Edge("D", "A", 15)
        );
        List<Edge> mst = Kruskal.computeMST(edges, Set.of("A", "B", "C", "D"));
        assertEquals(3, mst.size());
    }

    @Test
    void mst_singleNode_emptyMST() {
        List<Edge> mst = Kruskal.computeMST(List.of(), Set.of("A"));
        assertEquals(0, mst.size());
    }

    @Test
    void unionFind_pathCompression() {
        Kruskal.UnionFind uf = new Kruskal.UnionFind(Set.of("A", "B", "C", "D"));
        uf.union("A", "B");
        uf.union("B", "C");
        uf.union("C", "D");
        assertTrue(uf.connected("A", "D"));
        assertTrue(uf.connected("B", "D"));   // transitively connected
        assertTrue(uf.connected("A", "C"));   // transitively connected
        assertEquals(uf.find("A"), uf.find("D")); // all share same root
    }

    @Test
    void disconnectedGraph_throwsException() {
        // Two isolated nodes, no edges — no spanning tree exists
        assertThrows(IllegalArgumentException.class,
                () -> Kruskal.computeMST(List.of(), Set.of("A", "B")));
    }
}