package com.pb.account.infrastructure.persistence.adapter;

import com.pb.account.application.port.out.CuentaRepository;
import com.pb.account.domain.Cuenta;
import com.pb.account.infrastructure.persistence.entity.CuentaEntity;
import com.pb.account.infrastructure.persistence.mapper.CuentaMapper;
import com.pb.account.infrastructure.persistence.repository.CuentaJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CuentaPersistenceAdapter implements CuentaRepository {

    private final CuentaJpaRepository cuentaJpaRepository;
    private final CuentaMapper cuentaMapper;

    @Override
    public Cuenta save(Cuenta cuenta) {
        CuentaEntity entity = cuentaMapper.toEntity(cuenta);
        CuentaEntity entitySaved = cuentaJpaRepository.save(entity);
        return cuentaMapper.toDomain(entitySaved);
    }

    @Override
    public Optional<Cuenta> findById(Long id) {
        Optional<CuentaEntity> entityOptional = cuentaJpaRepository.findById(id);
        if (entityOptional.isEmpty()) {
            return Optional.empty();
        }

        CuentaEntity entity = entityOptional.get();
        Cuenta cuenta = cuentaMapper.toDomain(entity);
        return Optional.of(cuenta);
    }

    @Override
    public Optional<Cuenta> findByIdForUpdate(Long id) {
        Optional<CuentaEntity> entityOptional = cuentaJpaRepository.findByIdForUpdate(id);
        if (entityOptional.isEmpty()) {
            return Optional.empty();
        }

        CuentaEntity entity = entityOptional.get();
        Cuenta cuenta = cuentaMapper.toDomain(entity);
        return Optional.of(cuenta);
    }

    @Override
    public Optional<Cuenta> findByNumeroCuenta(String numeroCuenta) {
        Optional<CuentaEntity> entityOptional = cuentaJpaRepository.findByNumeroCuenta(numeroCuenta);
        if (entityOptional.isEmpty()) {
            return Optional.empty();
        }

        CuentaEntity entity = entityOptional.get();
        Cuenta cuenta = cuentaMapper.toDomain(entity);
        return Optional.of(cuenta);
    }

    @Override
    public List<Cuenta> findByClienteId(Long clienteId) {
        List<CuentaEntity> entities = cuentaJpaRepository.findByClienteId(clienteId);
        List<Cuenta> cuentas = new ArrayList<>();
        for (CuentaEntity entity : entities) {
            Cuenta cuenta = cuentaMapper.toDomain(entity);
            cuentas.add(cuenta);
        }
        return cuentas;
    }

}
