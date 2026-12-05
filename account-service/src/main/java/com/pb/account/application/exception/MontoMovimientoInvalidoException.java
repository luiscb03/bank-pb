package com.pb.account.application.exception;

public class MontoMovimientoInvalidoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public MontoMovimientoInvalidoException() {
        super("El valor del movimiento debe ser distinto de cero");
    }
}