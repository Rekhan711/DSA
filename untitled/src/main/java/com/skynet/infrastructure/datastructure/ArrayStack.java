package com.skynet.infrastructure.datastructure;

import com.skynet.application.exception.StackOverflowException;
import com.skynet.application.exception.StackUnderflowException;

import java.util.Objects;

public class ArrayStack<T> {

    public static final int DEFAULT_CAPACITY = 1024;

    private final Object[] items;
    private int size;
    private final String name;

    public ArrayStack(String name) {
        this(name, DEFAULT_CAPACITY);
    }

    public ArrayStack(String name, int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("capacity must be > 0");
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.items = new Object[capacity];
    }

    public void push(T item) {
        if (item == null) throw new IllegalArgumentException("item must not be null");
        if (size == items.length) throw new StackOverflowException(name);
        items[size++] = item;
    }

    @SuppressWarnings("unchecked")
    public T pop() {
        if (isEmpty()) throw new StackUnderflowException(name);
        T item = (T) items[--size];
        items[size] = null;
        return item;
    }

    @SuppressWarnings("unchecked")
    public T peek() {
        if (isEmpty()) throw new StackUnderflowException(name);
        return (T) items[size - 1];
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }
}
