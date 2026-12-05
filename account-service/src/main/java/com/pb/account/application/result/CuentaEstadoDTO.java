package com.pb.account.application.result;


import java.math.BigDecimal;

public record CuentaEstadoDTO(
        Long cuentaId,
        String numeroCuenta,
        String tipoCuenta,
        BigDecimal saldoInicial,
        BigDecimal saldoDisponible,
        boolean estado) {
}
