package com.pb.account.application.exception;

public class MovimientoNoExisteException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public MovimientoNoExisteException(Long id) {
        super("No existe un movimiento con el ID " + id);
    }
}