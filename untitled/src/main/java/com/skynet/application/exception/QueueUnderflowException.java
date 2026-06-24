package com.skynet.application.exception;

public class QueueUnderflowException extends EmptyStructureException {

    public QueueUnderflowException(String structureName) {
        super(structureName);
    }
}
