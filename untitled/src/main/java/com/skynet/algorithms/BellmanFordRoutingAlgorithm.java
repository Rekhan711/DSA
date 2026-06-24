package com.skynet.algorithms;

import com.skynet.domain.Edge;

import java.util.List;
import java.util.Map;

public class BellmanFordRoutingAlgorithm implements RoutingAlgorithm {

    @Override
    public ShortestPathResult compute(Map<String, List<Edge>> graph, String source, String target) {
        return BellmanFord.compute(graph, source, target);
    }
}
