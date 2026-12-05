package com.pb.account.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ActualizarCuentaRequestDTO(
        @NotBlank @Size(max = 50) String tipoCuenta,
        @NotNull Boolean estado) {
}
