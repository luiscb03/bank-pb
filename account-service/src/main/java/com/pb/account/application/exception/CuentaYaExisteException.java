package com.pb.account.application.exception;

public class CuentaYaExisteException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public CuentaYaExisteException() {
        super("Ya existe una cuenta con ese numero");
    }
}
