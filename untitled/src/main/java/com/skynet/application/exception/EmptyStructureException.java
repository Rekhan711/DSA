package com.skynet.application.exception;

public class EmptyStructureException extends RuntimeException {

    public EmptyStructureException(String structureName) {
        super("Cannot read from empty " + structureName);
    }
}