package com.pb.account.application.command;

import java.math.BigDecimal;

public record RegistrarMovimientoCommand(
        Long cuentaId,
        BigDecimal valor) {
}