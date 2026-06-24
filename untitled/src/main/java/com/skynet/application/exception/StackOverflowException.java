package com.skynet.application.exception;

public class StackOverflowException extends RuntimeException {

    public StackOverflowException(String structureName) {
        super("Cannot push to full " + structureName);
    }
}
