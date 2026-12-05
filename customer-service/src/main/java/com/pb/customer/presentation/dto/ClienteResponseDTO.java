package com.pb.customer.presentation.dto;

import com.pb.customer.domain.Cliente;

public record ClienteResponseDTO(
        Long id,
        String nombre,
        String genero,
        int edad,
        String identificacion,
        String direccion,
        String telefono,
        boolean activo) {

    public static ClienteResponseDTO fromDomain(Cliente cliente) {
        return new ClienteResponseDTO(
                cliente.getId(),
                cliente.getNombre(),
                cliente.getGenero(),
                cliente.getEdad(),
                cliente.getIdentificacion(),
                cliente.getDireccion(),
                cliente.getTelefono(),
                cliente.isActivo());
    }
}