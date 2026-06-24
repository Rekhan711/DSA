package com.skynet.algorithms;

import com.skynet.domain.Edge;

import java.util.List;
import java.util.Map;

public interface RoutingAlgorithm {

    ShortestPathResult compute(Map<String, List<Edge>> graph, String source, String target);
}
