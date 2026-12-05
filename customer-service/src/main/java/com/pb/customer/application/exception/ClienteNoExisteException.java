package com.pb.customer.application.exception;

public class ClienteNoExisteException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ClienteNoExisteException(Long id) {
        super("No existe un cliente con el ID " + id);
    }
}