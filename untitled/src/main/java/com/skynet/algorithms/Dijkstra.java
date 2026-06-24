package com.skynet.algorithms;

import com.skynet.application.exception.RouteNotFoundException;
import com.skynet.domain.Edge;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Set;

public final class Dijkstra {

    public static final double INF = Double.MAX_VALUE;

    private Dijkstra() {
    }

    public static ShortestPathResult compute(
            Map<String, List<Edge>> graph,
            String source,
            String target) {

        Objects.requireNonNull(graph, "graph must not be null");
        Objects.requireNonNull(source, "source must not be null");
        Objects.requireNonNull(target, "target must not be null");

        if (!graph.containsKey(source) || !graph.containsKey(target)) {
            throw new RouteNotFoundException(source, target);
        }

        Map<String, Double> dist = new HashMap<>();
        Map<String, String> prev = new HashMap<>();

        for (String node : graph.keySet()) {
            dist.put(node, INF);
        }
        dist.put(source, 0.0);

        PriorityQueue<NodeDist> pq =
                new PriorityQueue<>(Comparator.comparingDouble(NodeDist::distance));
        pq.offer(new NodeDist(0.0, source));

        Set<String> settled = new HashSet<>();

        while (!pq.isEmpty()) {
            NodeDist top = pq.poll();
            String node = top.code();

            if (settled.contains(node)) continue;
            settled.add(node);

            if (node.equals(target)) break;

            for (Edge edge : graph.getOrDefault(node, Collections.emptyList())) {
                if (edge.weight() < 0) {
                    throw new IllegalArgumentException("Dijkstra requires non-negative edge weights");
                }

                String neighbour = edge.to();
                if (settled.contains(neighbour)) continue;

                double newDist = top.distance() + edge.weight();
                if (newDist < dist.getOrDefault(neighbour, INF)) {
                    dist.put(neighbour, newDist);
                    prev.put(neighbour, node);
                    pq.offer(new NodeDist(newDist, neighbour));
                }
            }
        }

        double totalDist = dist.getOrDefault(target, INF);
        if (totalDist == INF) {
            throw new RouteNotFoundException(source, target);
        }

        return new ShortestPathResult(reconstructPath(prev, source, target), totalDist);
    }

    private static List<String> reconstructPath(
            Map<String, String> prev,
            String source,
            String target) {

        Deque<String> stack = new ArrayDeque<>();
        String current = target;
        while (current != null) {
            stack.push(current);
            current = prev.get(current);
        }

        List<String> path = new ArrayList<>(stack.size());
        while (!stack.isEmpty()) path.add(stack.pop());

        if (path.isEmpty() || !path.get(0).equals(source)) {
            throw new RouteNotFoundException(source, target);
        }
        return path;
    }

    private record NodeDist(double distance, String code) {
    }
}
