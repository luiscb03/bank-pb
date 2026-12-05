package com.pb.customer.presentation.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CrearClienteRequestDTO(
        @NotBlank @Size(max = 255) String nombre,
        @NotBlank @Size(max = 50) String genero,
        @NotNull @Min(0) Integer edad,
        @NotBlank @Size(max = 50) String identificacion,
        @NotBlank @Size(max = 255) String direccion,
        @NotBlank @Size(max = 30) String telefono,
        @NotBlank String contrasena) {
}
