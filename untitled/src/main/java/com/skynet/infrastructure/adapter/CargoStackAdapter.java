package com.skynet.infrastructure.adapter;

import com.skynet.application.port.IStack;
import com.skynet.infrastructure.datastructure.ArrayStack;

public class CargoStackAdapter<T> implements IStack<T> {

    private final ArrayStack<T> stack;

    public CargoStackAdapter() {
        this(ArrayStack.DEFAULT_CAPACITY);
    }

    public CargoStackAdapter(int capacity) {
        this.stack = new ArrayStack<>("cargo stack", capacity);
    }

    @Override
    public void push(T item) {
        if (item == null) throw new IllegalArgumentException("Cargo item must not be null");
        stack.push(item);
    }

    @Override
    public T pop() {
        return stack.pop();
    }

    @Override
    public T peek() {
        return stack.peek();
    }

    @Override
    public boolean isEmpty() {
        return stack.isEmpty();
    }

    @Override
    public int size() {
        return stack.size();
    }
}
