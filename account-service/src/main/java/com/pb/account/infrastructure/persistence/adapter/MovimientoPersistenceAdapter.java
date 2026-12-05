package com.pb.account.infrastructure.persistence.adapter;

import com.pb.account.application.port.out.MovimientoRepository;
import com.pb.account.domain.Movimiento;
import com.pb.account.infrastructure.persistence.entity.MovimientoEntity;
import com.pb.account.infrastructure.persistence.mapper.MovimientoMapper;
import com.pb.account.infrastructure.persistence.repository.MovimientoJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MovimientoPersistenceAdapter implements MovimientoRepository {

    private final MovimientoJpaRepository movimientoJpaRepository;
    private final MovimientoMapper movimientoMapper;

    @Override
    public Movimiento save(Movimiento movimiento) {
        MovimientoEntity entity = movimientoMapper.toEntity(movimiento);
        MovimientoEntity entitySaved = movimientoJpaRepository.save(entity);
        return movimientoMapper.toDomain(entitySaved);
    }

    @Override
    public Optional<Movimiento> findById(Long id) {
        Optional<MovimientoEntity> entityOptional = movimientoJpaRepository.findById(id);
        if (entityOptional.isEmpty()) {
            return Optional.empty();
        }

        MovimientoEntity entity = entityOptional.get();
        Movimiento movimiento = movimientoMapper.toDomain(entity);
        return Optional.of(movimiento);
    }

    @Override
    public Optional<Movimiento> findByIdForUpdate(Long id) {
        Optional<MovimientoEntity> entityOptional = movimientoJpaRepository.findByIdForUpdate(id);
        if (entityOptional.isEmpty()) {
            return Optional.empty();
        }

        MovimientoEntity entity = entityOptional.get();
        Movimiento movimiento = movimientoMapper.toDomain(entity);
        return Optional.of(movimiento);
    }

    @Override
    public List<Movimiento> findByCuentaId(Long cuentaId) {
        List<MovimientoEntity> entities = movimientoJpaRepository.findByCuentaIdOrderByFechaAsc(cuentaId);
        List<Movimiento> movimientos = new ArrayList<>();
        for (MovimientoEntity entity : entities) {
            Movimiento movimiento = movimientoMapper.toDomain(entity);
            movimientos.add(movimiento);
        }
        return movimientos;
    }

    @Override
    public List<Movimiento> findByCuentaIdInAndFechaGreaterThanEqualAndFechaLessThan(List<Long> cuentaIds,
            LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        List<MovimientoEntity> entities = movimientoJpaRepository
                .findByCuentaIdInAndFechaGreaterThanEqualAndFechaLessThan(cuentaIds, fechaInicio, fechaFin);
        List<Movimiento> movimientos = new ArrayList<>();
        for (MovimientoEntity entity : entities) {
            Movimiento movimiento = movimientoMapper.toDomain(entity);
            movimientos.add(movimiento);
        }
        return movimientos;
    }

    @Override
    public List<Movimiento> findByMovimientoRelacionadoId(Long movimientoRelacionadoId) {
        List<MovimientoEntity> entities = movimientoJpaRepository
                .findByMovimientoRelacionadoId(movimientoRelacionadoId);
        List<Movimiento> movimientos = new ArrayList<>();
        for (MovimientoEntity entity : entities) {
            Movimiento movimiento = movimientoMapper.toDomain(entity);
            movimientos.add(movimiento);
        }
        return movimientos;
    }
}
