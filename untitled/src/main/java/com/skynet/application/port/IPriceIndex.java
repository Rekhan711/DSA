package com.skynet.application.port;

import com.skynet.domain.Flight;

import java.util.List;

public interface IPriceIndex {

    void add(double price, Flight flight);

    List<Flight> findInRange(double minPrice, double maxPrice);

    void remove(double price, Flight flight);

    int size();
}