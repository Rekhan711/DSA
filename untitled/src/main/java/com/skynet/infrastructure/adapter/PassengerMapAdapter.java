package com.skynet.infrastructure.adapter;

import com.skynet.application.port.IMap;
import com.skynet.infrastructure.datastructure.SimpleHashTable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

public class PassengerMapAdapter<K, V> implements IMap<K, V> {

    private final SimpleHashTable<K, V> map = new SimpleHashTable<>();

    @Override
    public void put(K key, V value) {
        Objects.requireNonNull(key, "key must not be null");
        Objects.requireNonNull(value, "value must not be null");
        map.put(key, value);
    }

    @Override
    public V get(K key) {
        return map.get(key);
    }

    @Override
    public boolean containsKey(K key) {
        return map.containsKey(key);
    }

    @Override
    public void remove(K key) {
        map.remove(key);
    }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public boolean isEmpty() {
        return map.isEmpty();
    }

    @Override
    public Set<K> keySet() {
        return Collections.unmodifiableSet(new LinkedHashSet<>(map.keySet()));
    }

    @Override
    public Collection<V> values() {
        return Collections.unmodifiableCollection(new ArrayList<>(map.values()));
    }
}
