package com.pb.account.application.exception;

public class CuentaInactivaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public CuentaInactivaException() {
        super("La cuenta esta inactiva");
    }
}
