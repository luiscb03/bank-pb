package com.pb.account.application.command;

public record ProcesarClienteEventCommand(
        Long clienteId,
        String nombre,
        boolean activo,
        String tipoEvento) {
}
