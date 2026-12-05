package com.pb.account.application.exception;

public class CuentaNoExisteException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public CuentaNoExisteException(Long id) {
        super("No existe una cuenta con el ID " + id);
    }
}