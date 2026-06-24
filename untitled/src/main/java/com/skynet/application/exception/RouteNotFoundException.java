package com.skynet.application.exception;

public class RouteNotFoundException extends RuntimeException {

    public RouteNotFoundException(String from, String to) {
        super(String.format("No route found from '%s' to '%s'", from, to));
    }

    public RouteNotFoundException(String message) {
        super(message);
    }
}