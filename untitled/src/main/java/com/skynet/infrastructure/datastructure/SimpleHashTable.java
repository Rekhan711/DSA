package com.skynet.infrastructure.datastructure;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class SimpleHashTable<K, V> {

    private static final int DEFAULT_CAPACITY = 16;
    private static final double MAX_LOAD_FACTOR = 0.75;

    private Node<K, V>[] buckets;
    private int size;

    @SuppressWarnings("unchecked")
    public SimpleHashTable() {
        this.buckets = (Node<K, V>[]) new Node[DEFAULT_CAPACITY];
    }

    public void put(K key, V value) {
        Objects.requireNonNull(key, "key must not be null");
        Objects.requireNonNull(value, "value must not be null");
        if ((size + 1.0) / buckets.length > MAX_LOAD_FACTOR) resize();
        putInto(buckets, key, value, true);
    }

    public V get(K key) {
        Objects.requireNonNull(key, "key must not be null");
        Node<K, V> node = findNode(key);
        return node == null ? null : node.value;
    }

    public boolean containsKey(K key) {
        Objects.requireNonNull(key, "key must not be null");
        return findNode(key) != null;
    }

    public void remove(K key) {
        Objects.requireNonNull(key, "key must not be null");
        int index = indexFor(key, buckets.length);
        Node<K, V> current = buckets[index];
        Node<K, V> previous = null;
        while (current != null) {
            if (current.key.equals(key)) {
                if (previous == null) buckets[index] = current.next;
                else previous.next = current.next;
                size--;
                return;
            }
            previous = current;
            current = current.next;
        }
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public Set<K> keySet() {
        Set<K> keys = new LinkedHashSet<>();
        for (Node<K, V> bucket : buckets) {
            for (Node<K, V> current = bucket; current != null; current = current.next) {
                keys.add(current.key);
            }
        }
        return keys;
    }

    public Collection<V> values() {
        List<V> values = new ArrayList<>();
        for (Node<K, V> bucket : buckets) {
            for (Node<K, V> current = bucket; current != null; current = current.next) {
                values.add(current.value);
            }
        }
        return values;
    }

    private Node<K, V> findNode(K key) {
        int index = indexFor(key, buckets.length);
        for (Node<K, V> current = buckets[index]; current != null; current = current.next) {
            if (current.key.equals(key)) return current;
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        Node<K, V>[] old = buckets;
        buckets = (Node<K, V>[]) new Node[old.length * 2];
        int oldSize = size;
        size = 0;
        for (Node<K, V> bucket : old) {
            for (Node<K, V> current = bucket; current != null; current = current.next) {
                putInto(buckets, current.key, current.value, true);
            }
        }
        size = oldSize;
    }

    private void putInto(Node<K, V>[] target, K key, V value, boolean countNew) {
        int index = indexFor(key, target.length);
        for (Node<K, V> current = target[index]; current != null; current = current.next) {
            if (current.key.equals(key)) {
                current.value = value;
                return;
            }
        }
        target[index] = new Node<>(key, value, target[index]);
        if (countNew) size++;
    }

    private int indexFor(K key, int capacity) {
        return (key.hashCode() & 0x7fffffff) % capacity;
    }

    private static final class Node<K, V> {
        private final K key;
        private V value;
        private Node<K, V> next;

        private Node(K key, V value, Node<K, V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }
}
