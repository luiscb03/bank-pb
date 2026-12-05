package com.pb.account.infrastructure.persistence.repository;

import com.pb.account.infrastructure.persistence.entity.CuentaEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CuentaJpaRepository extends JpaRepository<CuentaEntity, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select cuenta from CuentaEntity cuenta where cuenta.id = :id")
    Optional<CuentaEntity> findByIdForUpdate(@Param("id") Long id);

    Optional<CuentaEntity> findByNumeroCuenta(String numeroCuenta);

    List<CuentaEntity> findByClienteId(Long clienteId);
}
