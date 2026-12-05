package com.pb.customer.application.command;

public record CrearClienteCommand(
        String nombre,
        String genero,
        int edad,
        String identificacion,
        String direccion,
        String telefono,
        String contrasena) {
}