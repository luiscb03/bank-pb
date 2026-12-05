package com.pb.account.application.result;


import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MovimientoEstadoDTO(
        LocalDateTime fecha,
        String cliente,
        String numeroCuenta,
        String tipoCuenta,
        BigDecimal saldoInicial,
        boolean estado,
        String tipoMovimiento,
        BigDecimal valor,
        BigDecimal saldoDisponible) {
}
