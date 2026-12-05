package com.pb.account.application.exception;

public class ClienteNoDisponibleException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ClienteNoDisponibleException() {
        super("El cliente no existe o esta inactivo");
    }
}
