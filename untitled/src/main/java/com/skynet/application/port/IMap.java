package com.skynet.application.port;

import java.util.Collection;
import java.util.Set;

public interface IMap<K, V> {

    void put(K key, V value);

    V get(K key);

    boolean containsKey(K key);

    void remove(K key);

    int size();

    boolean isEmpty();

    Set<K> keySet();

    Collection<V> values();
}