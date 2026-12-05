package com.pb.account.application.command;

public record ActualizarCuentaCommand(
        String tipoCuenta,
        boolean estado) {
}
