package com.pb.account.infrastructure.persistence.repository;

import com.pb.account.infrastructure.persistence.entity.ClienteProjectionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteProjectionJpaRepository extends JpaRepository<ClienteProjectionEntity, Long> {
}
