package com.pb.account.domain;

import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
public final class Movimiento {

    private final Long id;
    private final Long cuentaId;
    private final LocalDateTime fecha;
    private final String tipoMovimiento;
    private final BigDecimal valor;
    private final BigDecimal saldo;
    private final Long movimientoRelacionadoId;

    public Movimiento(Long id, Long cuentaId, LocalDateTime fecha, String tipoMovimiento,
            BigDecimal valor, BigDecimal saldo, Long movimientoRelacionadoId) {
        this.id = id;
        this.cuentaId = cuentaId;
        this.fecha = fecha;
        this.tipoMovimiento = tipoMovimiento;
        this.valor = valor;
        this.saldo = saldo;
        this.movimientoRelacionadoId = movimientoRelacionadoId;
    }
}