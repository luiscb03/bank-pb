package com.pb.customer.application.command;

public record ActualizarClienteParcialCommand(
        String nombre,
        String genero,
        Integer edad,
        String identificacion,
        String direccion,
        String telefono,
        String contrasena) {
}
