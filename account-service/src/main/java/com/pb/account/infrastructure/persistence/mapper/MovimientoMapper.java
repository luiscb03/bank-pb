package com.pb.account.infrastructure.persistence.mapper;

import com.pb.account.domain.Movimiento;
import com.pb.account.infrastructure.persistence.entity.MovimientoEntity;
import org.springframework.stereotype.Component;

@Component
public class MovimientoMapper {

    public MovimientoEntity toEntity(Movimiento movimiento) {
        return new MovimientoEntity(
                movimiento.getId(),
                movimiento.getCuentaId(),
                movimiento.getFecha(),
                movimiento.getTipoMovimiento(),
                movimiento.getValor(),
                movimiento.getSaldo(),
                movimiento.getMovimientoRelacionadoId());
    }

    public Movimiento toDomain(MovimientoEntity entity) {
        return new Movimiento(
                entity.getId(),
                entity.getCuentaId(),
                entity.getFecha(),
                entity.getTipoMovimiento(),
                entity.getValor(),
                entity.getSaldo(),
                entity.getMovimientoRelacionadoId());
    }
}
