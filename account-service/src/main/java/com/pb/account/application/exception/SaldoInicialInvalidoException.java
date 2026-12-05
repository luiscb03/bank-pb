package com.pb.account.application.exception;

public class SaldoInicialInvalidoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public SaldoInicialInvalidoException() {
        super("El saldo inicial debe ser mayor o igual a cero");
    }
}
