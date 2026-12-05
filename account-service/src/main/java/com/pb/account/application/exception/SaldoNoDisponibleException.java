package com.pb.account.application.exception;

public class SaldoNoDisponibleException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public SaldoNoDisponibleException() {
        super("Saldo no disponible");
    }
}