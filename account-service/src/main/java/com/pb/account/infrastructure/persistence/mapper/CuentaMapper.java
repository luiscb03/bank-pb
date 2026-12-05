package com.pb.account.infrastructure.persistence.mapper;

import com.pb.account.domain.Cuenta;
import com.pb.account.infrastructure.persistence.entity.CuentaEntity;
import org.springframework.stereotype.Component;

@Component
public class CuentaMapper {

    public CuentaEntity toEntity(Cuenta cuenta) {
        return new CuentaEntity(
                cuenta.getId(),
                cuenta.getNumeroCuenta(),
                cuenta.getTipoCuenta(),
                cuenta.getSaldoInicial(),
                cuenta.getSaldoDisponible(),
                cuenta.isEstado(),
                cuenta.getClienteId());
    }

    public Cuenta toDomain(CuentaEntity entity) {
        return new Cuenta(
                entity.getId(),
                entity.getNumeroCuenta(),
                entity.getTipoCuenta(),
                entity.getSaldoInicial(),
                entity.getSaldoDisponible(),
                entity.isEstado(),
                entity.getClienteId());
    }
}
