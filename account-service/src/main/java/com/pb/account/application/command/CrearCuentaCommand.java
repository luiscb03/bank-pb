package com.pb.account.application.command;

import java.math.BigDecimal;

public record CrearCuentaCommand(
        Long clienteId,
        String numeroCuenta,
        String tipoCuenta,
        BigDecimal saldoInicial) {
}