package com.pb.account.infrastructure.persistence.repository;

import com.pb.account.infrastructure.persistence.entity.MovimientoEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MovimientoJpaRepository extends JpaRepository<MovimientoEntity, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select movimiento from MovimientoEntity movimiento where movimiento.id = :id")
    Optional<MovimientoEntity> findByIdForUpdate(@Param("id") Long id);

    List<MovimientoEntity> findByCuentaIdOrderByFechaAsc(Long cuentaId);

    List<MovimientoEntity> findByCuentaIdInAndFechaGreaterThanEqualAndFechaLessThan(List<Long> cuentaIds,
            LocalDateTime fechaInicio, LocalDateTime fechaFin);

    List<MovimientoEntity> findByMovimientoRelacionadoId(Long movimientoRelacionadoId);
}
