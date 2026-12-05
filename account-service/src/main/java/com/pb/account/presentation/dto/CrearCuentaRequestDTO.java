package com.pb.account.presentation.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CrearCuentaRequestDTO(
        @NotNull Long clienteId,
        @NotBlank @Size(max = 50) String numeroCuenta,
        @NotBlank @Size(max = 50) String tipoCuenta,
        @NotNull @DecimalMin("0.00") @Digits(integer = 17, fraction = 2) BigDecimal saldoInicial) {
}
