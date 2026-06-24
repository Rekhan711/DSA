package com.skynet.domain;

public enum TicketClass {

    PLATINUM(3),

    GOLD(2),

    ECONOMY(1);

    private final int priority;

    TicketClass(int priority) {
        this.priority = priority;
    }

    public int getPriority() {
        return priority;
    }
}