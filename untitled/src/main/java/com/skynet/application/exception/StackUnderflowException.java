package com.skynet.application.exception;

public class StackUnderflowException extends EmptyStructureException {

    public StackUnderflowException(String structureName) {
        super(structureName);
    }
}
