package com.skynet.application.exception;

public class DuplicatePnrException extends RuntimeException {

    public DuplicatePnrException(String pnr) {
        super(String.format("Passenger with PNR '%s' is already registered", pnr));
    }
}