package com.pb.customer.presentation.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ActualizarClienteParcialRequestDTO(
        @Pattern(regexp = ".*\\S.*", message = "no debe estar vacio") @Size(max = 255)
        String nombre,

        @Pattern(regexp = ".*\\S.*", message = "no debe estar vacio") @Size(max = 50)
        String genero,

        @Min(0)
        Integer edad,

        @Pattern(regexp = ".*\\S.*", message = "no debe estar vacio") @Size(max = 50)
        String identificacion,

        @Pattern(regexp = ".*\\S.*", message = "no debe estar vacio") @Size(max = 255)
        String direccion,

        @Pattern(regexp = ".*\\S.*", message = "no debe estar vacio") @Size(max = 30)
        String telefono,

        @Pattern(regexp = ".*\\S.*", message = "no debe estar vacia")
        String contrasena) {
}
