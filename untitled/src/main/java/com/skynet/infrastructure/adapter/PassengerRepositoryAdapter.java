package com.skynet.infrastructure.adapter;

import com.skynet.algorithms.KMP;
import com.skynet.application.exception.DuplicatePnrException;
import com.skynet.application.port.IMap;
import com.skynet.application.port.PassengerRepository;
import com.skynet.domain.Passenger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Adapter: IMap → PassengerRepository.
 * Implements Repository pattern on top of IMap abstraction for passenger storage.
 */
public class PassengerRepositoryAdapter implements PassengerRepository {

    private final IMap<String, Passenger> storage;

    public PassengerRepositoryAdapter(IMap<String, Passenger> storage) {
        this.storage = Objects.requireNonNull(storage, "storage must not be null");
    }

    @Override
public void save(Passenger passenger) {
    Objects.requireNonNull(passenger, "passenger must not be null");

    String pnr = passenger.getPnr().toUpperCase();

    if (storage.containsKey(pnr)) {
        throw new DuplicatePnrException(pnr);
    }

    storage.put(pnr, passenger);
}

    @Override
    public Optional<Passenger> findByPnr(String pnr) {
        Objects.requireNonNull(pnr, "pnr must not be null");
        return Optional.ofNullable(storage.get(pnr.toUpperCase()));
    }

    @Override
    public List<Passenger> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public List<Passenger> searchByName(String nameFragment) {
        Objects.requireNonNull(nameFragment, "nameFragment must not be null");
        if (nameFragment.isBlank()) {
            return findAll();
        }

        List<Passenger> results = new ArrayList<>();
        for (Passenger p : storage.values()) {
            // KMP search: O(|name| + |fragment|) per passenger
            if (KMP.contains(p.getName(), nameFragment)) {
                results.add(p);
            }
        }
        return results;
    }

    @Override
    public void deleteByPnr(String pnr) {
        Objects.requireNonNull(pnr, "pnr must not be null");
        storage.remove(pnr.toUpperCase());
    }

    @Override
    public boolean existsByPnr(String pnr) {
        Objects.requireNonNull(pnr, "pnr must not be null");
        return storage.containsKey(pnr.toUpperCase());
    }

    @Override
    public int count() {
        return storage.size();
    }
}
