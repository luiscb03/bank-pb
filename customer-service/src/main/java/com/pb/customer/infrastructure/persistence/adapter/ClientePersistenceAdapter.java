package com.pb.customer.infrastructure.persistence.adapter;

import com.pb.customer.application.exception.ClienteYaExisteException;
import com.pb.customer.application.port.out.ClienteRepository;
import com.pb.customer.domain.Cliente;
import com.pb.customer.infrastructure.persistence.entity.ClienteEntity;
import com.pb.customer.infrastructure.persistence.mapper.ClienteMapper;
import com.pb.customer.infrastructure.persistence.repository.ClienteJpaRepository;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ClientePersistenceAdapter implements ClienteRepository {

    private final ClienteJpaRepository clienteJpaRepository;
    private final ClienteMapper clienteMapper;

    @Override
    public Cliente save(Cliente cliente) {
        ClienteEntity entity = clienteMapper.toEntity(cliente);
        try {
            ClienteEntity entitySaved = clienteJpaRepository.save(entity);
            return clienteMapper.toDomain(entitySaved);
        } catch (DataIntegrityViolationException exception) {
            if (isIdentificationConflict(exception)) {
                throw new ClienteYaExisteException();
            }
            throw exception;
        }
    }

    @Override
    public Optional<Cliente> findById(Long id) {
        Optional<ClienteEntity> entityOptional = clienteJpaRepository.findByIdAndActivoTrue(id);
        if (entityOptional.isEmpty()) {
            return Optional.empty();
        }

        ClienteEntity entity = entityOptional.get();
        Cliente cliente = clienteMapper.toDomain(entity);
        return Optional.of(cliente);
    }

    @Override
    public Optional<Cliente> findByIdIncludingInactive(Long id) {
        Optional<ClienteEntity> entityOptional = clienteJpaRepository.findById(id);
        if (entityOptional.isEmpty()) {
            return Optional.empty();
        }

        ClienteEntity entity = entityOptional.get();
        Cliente cliente = clienteMapper.toDomain(entity);
        return Optional.of(cliente);
    }

    @Override
    public Optional<Cliente> findByIdentificacion(String identificacion) {
        Optional<ClienteEntity> entityOptional = clienteJpaRepository.findByIdentificacion(identificacion);
        if (entityOptional.isEmpty()) {
            return Optional.empty();
        }

        ClienteEntity entity = entityOptional.get();
        Cliente cliente = clienteMapper.toDomain(entity);
        return Optional.of(cliente);
    }

    @Override
    public List<Cliente> findAll() {
        List<ClienteEntity> entities = clienteJpaRepository.findAllByActivoTrue();
        List<Cliente> clientes = new ArrayList<>();
        for (ClienteEntity entity : entities) {
            Cliente cliente = clienteMapper.toDomain(entity);
            clientes.add(cliente);
        }
        return clientes;
    }

    private boolean isIdentificationConflict(DataIntegrityViolationException exception) {
        Throwable cause = exception;
        while (cause != null) {
            if (cause instanceof ConstraintViolationException constraintViolation
                    && "uk_clientes_identificacion".equals(constraintViolation.getConstraintName())) {
                return true;
            }
            cause = cause.getCause();
        }

        return false;
    }

}
