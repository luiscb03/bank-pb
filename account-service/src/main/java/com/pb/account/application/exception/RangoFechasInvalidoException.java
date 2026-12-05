package com.pb.account.application.exception;

public class RangoFechasInvalidoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RangoFechasInvalidoException() {
        super("La fecha de inicio debe ser anterior o igual a la fecha de fin");
    }
}