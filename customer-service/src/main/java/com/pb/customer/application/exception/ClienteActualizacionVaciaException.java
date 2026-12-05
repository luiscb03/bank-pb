package com.pb.customer.application.exception;

public class ClienteActualizacionVaciaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ClienteActualizacionVaciaException() {
        super("Debe enviar al menos un campo para actualizar");
    }
}
