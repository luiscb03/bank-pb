package com.pb.account.infrastructure.persistence.adapter;

import com.pb.account.application.port.out.ClienteProjectionRepository;
import com.pb.account.application.port.out.ClienteProjectionRepository.ClienteProjection;
import com.pb.account.infrastructure.persistence.entity.ClienteProjectionEntity;
import com.pb.account.infrastructure.persistence.mapper.ClienteProjectionMapper;
import com.pb.account.infrastructure.persistence.repository.ClienteProjectionJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ClienteProjectionPersistenceAdapter implements ClienteProjectionRepository {

    private final ClienteProjectionJpaRepository clienteProjectionJpaRepository;
    private final ClienteProjectionMapper clienteProjectionMapper;

    @Override
    public Optional<ClienteProjection> findById(Long clienteId) {
        Optional<ClienteProjectionEntity> entityOptional = clienteProjectionJpaRepository.findById(clienteId);
        if (entityOptional.isEmpty()) {
            return Optional.empty();
        }

        ClienteProjectionEntity entity = entityOptional.get();
        ClienteProjection clienteProjection = clienteProjectionMapper.toDomain(entity);
        return Optional.of(clienteProjection);
    }

    @Override
    public ClienteProjection save(ClienteProjection clienteProjection) {
        ClienteProjectionEntity entity = clienteProjectionMapper.toEntity(clienteProjection);
        ClienteProjectionEntity entitySaved = clienteProjectionJpaRepository.save(entity);
        return clienteProjectionMapper.toDomain(entitySaved);
    }
}
