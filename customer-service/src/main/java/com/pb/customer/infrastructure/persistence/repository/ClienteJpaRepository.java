package com.pb.customer.infrastructure.persistence.repository;

import com.pb.customer.infrastructure.persistence.entity.ClienteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClienteJpaRepository extends JpaRepository<ClienteEntity, Long> {

    Optional<ClienteEntity> findByIdAndActivoTrue(Long id);

    Optional<ClienteEntity> findByIdentificacion(String identificacion);

    List<ClienteEntity> findAllByActivoTrue();
}
