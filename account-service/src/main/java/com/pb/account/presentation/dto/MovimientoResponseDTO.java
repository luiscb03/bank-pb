package com.pb.account.presentation.dto;

import com.pb.account.domain.Movimiento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MovimientoResponseDTO(
        Long id,
        Long cuentaId,
        LocalDateTime fecha,
        String tipoMovimiento,
        BigDecimal valor,
        BigDecimal saldo,
        Long movimientoRelacionadoId) {

    public static MovimientoResponseDTO fromDomain(Movimiento movimiento) {
        return new MovimientoResponseDTO(
                movimiento.getId(),
                movimiento.getCuentaId(),
                movimiento.getFecha(),
                movimiento.getTipoMovimiento(),
                movimiento.getValor(),
                movimiento.getSaldo(),
                movimiento.getMovimientoRelacionadoId());
    }
}
