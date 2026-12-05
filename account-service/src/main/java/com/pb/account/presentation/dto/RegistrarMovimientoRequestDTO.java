package com.pb.account.presentation.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record RegistrarMovimientoRequestDTO(
        @NotNull Long cuentaId,
        @NotNull @Digits(integer = 17, fraction = 2) BigDecimal valor) {
}
