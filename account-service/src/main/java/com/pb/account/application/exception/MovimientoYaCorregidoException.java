package com.pb.account.application.exception;

public class MovimientoYaCorregidoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public MovimientoYaCorregidoException() {
        super("El movimiento ya fue corregido");
    }
}