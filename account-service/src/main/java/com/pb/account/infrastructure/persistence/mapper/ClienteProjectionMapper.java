package com.pb.account.infrastructure.persistence.mapper;

import com.pb.account.application.port.out.ClienteProjectionRepository.ClienteProjection;
import com.pb.account.infrastructure.persistence.entity.ClienteProjectionEntity;
import org.springframework.stereotype.Component;

@Component
public class ClienteProjectionMapper {

    public ClienteProjectionEntity toEntity(ClienteProjection clienteProjection) {
        return new ClienteProjectionEntity(
                clienteProjection.id(),
                clienteProjection.nombre(),
                clienteProjection.activo());
    }

    public ClienteProjection toDomain(ClienteProjectionEntity entity) {
        return new ClienteProjection(entity.getId(), entity.getNombre(), entity.isActivo());
    }
}
