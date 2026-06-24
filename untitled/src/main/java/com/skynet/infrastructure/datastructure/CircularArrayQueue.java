package com.skynet.infrastructure.datastructure;

import com.skynet.application.exception.QueueUnderflowException;

import java.util.Objects;

public class CircularArrayQueue<T> {

    private static final int DEFAULT_CAPACITY = 1024;

    private Object[] items;
    private int front;
    private int rear;
    private int size;
    private final String name;

    public CircularArrayQueue(String name) {
        this(name, DEFAULT_CAPACITY);
    }

    public CircularArrayQueue(String name, int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("capacity must be > 0");
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.items = new Object[capacity];
    }

    public void enqueue(T item) {
        if (item == null) throw new IllegalArgumentException("item must not be null");
        ensureCapacity();
        items[rear] = item;
        rear = (rear + 1) % items.length;
        size++;
    }

    @SuppressWarnings("unchecked")
    public T dequeue() {
        if (isEmpty()) throw new QueueUnderflowException(name);
        T item = (T) items[front];
        items[front] = null;
        front = (front + 1) % items.length;
        size--;
        return item;
    }

    @SuppressWarnings("unchecked")
    public T front() {
        if (isEmpty()) throw new QueueUnderflowException(name);
        return (T) items[front];
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    private void ensureCapacity() {
        if (size < items.length) return;

        Object[] grown = new Object[items.length * 2];
        for (int i = 0; i < size; i++) {
            grown[i] = items[(front + i) % items.length];
        }
        items = grown;
        front = 0;
        rear = size;
    }
}
