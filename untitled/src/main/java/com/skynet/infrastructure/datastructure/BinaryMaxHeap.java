package com.skynet.infrastructure.datastructure;

import com.skynet.application.exception.QueueUnderflowException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class BinaryMaxHeap<T> {

    private final List<T> heap = new ArrayList<>();
    private final Comparator<T> comparator;
    private final String name;

    public BinaryMaxHeap(String name, Comparator<T> comparator) {
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.comparator = Objects.requireNonNull(comparator, "comparator must not be null");
    }

    public void insert(T item) {
        if (item == null) throw new IllegalArgumentException("item must not be null");
        heap.add(item);
        siftUp(heap.size() - 1);
    }

    public T extractMax() {
        if (isEmpty()) throw new QueueUnderflowException(name);
        T max = heap.get(0);
        T last = heap.remove(heap.size() - 1);
        if (!heap.isEmpty()) {
            heap.set(0, last);
            siftDown(0);
        }
        return max;
    }

    public T peekMax() {
        if (isEmpty()) throw new QueueUnderflowException(name);
        return heap.get(0);
    }

    public boolean isEmpty() {
        return heap.isEmpty();
    }

    public int size() {
        return heap.size();
    }

    private void siftUp(int index) {
        int current = index;
        while (current > 0) {
            int parent = (current - 1) / 2;
            if (comparator.compare(heap.get(current), heap.get(parent)) <= 0) break;
            swap(current, parent);
            current = parent;
        }
    }

    private void siftDown(int index) {
        int current = index;
        while (true) {
            int left = current * 2 + 1;
            int right = current * 2 + 2;
            int largest = current;

            if (left < heap.size() && comparator.compare(heap.get(left), heap.get(largest)) > 0) {
                largest = left;
            }
            if (right < heap.size() && comparator.compare(heap.get(right), heap.get(largest)) > 0) {
                largest = right;
            }
            if (largest == current) break;
            swap(current, largest);
            current = largest;
        }
    }

    private void swap(int first, int second) {
        T temp = heap.get(first);
        heap.set(first, heap.get(second));
        heap.set(second, temp);
    }
}
