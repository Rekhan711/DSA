package com.skynet.infrastructure.adapter;

import com.skynet.application.port.IPriceIndex;
import com.skynet.domain.Flight;
import com.skynet.infrastructure.datastructure.AvlPriceTree;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class PriceIndexAdapter implements IPriceIndex {

    private final AvlPriceTree index = new AvlPriceTree();

    @Override
    public void add(double price, Flight flight) {
        Objects.requireNonNull(flight, "flight must not be null");
        index.add(price, flight);
    }

    @Override
    public List<Flight> findInRange(double minPrice, double maxPrice) {
        if (minPrice > maxPrice) return Collections.emptyList();
        return Collections.unmodifiableList(index.findInRange(minPrice, maxPrice));
    }

    @Override
    public void remove(double price, Flight flight) {
        index.remove(price, flight);
    }

    @Override
    public int size() {
        return index.size();
    }
}
