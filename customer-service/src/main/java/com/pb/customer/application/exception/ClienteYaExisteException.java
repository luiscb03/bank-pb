package com.pb.customer.application.exception;

public class ClienteYaExisteException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ClienteYaExisteException() {
        super("Ya existe un cliente con esa identificacion");
    }
}
