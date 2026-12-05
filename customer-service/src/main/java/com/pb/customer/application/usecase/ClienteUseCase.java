package com.pb.customer.application.usecase;

import com.pb.customer.application.command.ActualizarClienteCommand;
import com.pb.customer.application.command.ActualizarClienteParcialCommand;
import com.pb.customer.application.command.CrearClienteCommand;
import com.pb.customer.application.event.ClienteEvent;
import com.pb.customer.application.exception.ClienteNoExisteException;
import com.pb.customer.application.exception.ClienteActualizacionVaciaException;
import com.pb.customer.application.exception.ClienteYaExisteException;
import com.pb.customer.application.port.out.ClienteEventPublisher;
import com.pb.customer.application.port.out.ClienteRepository;
import com.pb.customer.application.port.out.PasswordHasher;
import com.pb.customer.domain.Cliente;
import lombok.RequiredArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
public class ClienteUseCase {

    private final ClienteRepository clienteRepository;
    private final PasswordHasher passwordHasher;
    private final ClienteEventPublisher clienteEventPublisher;

    public Cliente createCliente(CrearClienteCommand command) {
        String identification = command.identificacion();
        Optional<Cliente> existingClient = clienteRepository.findByIdentificacion(identification);
        if (existingClient.isPresent()) {
            throw new ClienteYaExisteException();
        }

        Cliente cliente = Cliente.builder()
                .nombre(command.nombre())
                .genero(command.genero())
                .edad(command.edad())
                .identificacion(identification)
                .direccion(command.direccion())
                .telefono(command.telefono())
                .contrasenaHash(passwordHasher.hash(command.contrasena()))
                .build();

        Cliente created = clienteRepository.save(cliente);
        publishEvent(created, "CREADO");
        return created;
    }

    public Cliente getClienteById(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ClienteNoExisteException(id));
    }

    public List<Cliente> getAllClientes() {
        return clienteRepository.findAll();
    }

    public Cliente updateCliente(Long id, ActualizarClienteCommand command) {
        Cliente cliente = getClienteById(id);
        String previousName = cliente.getNombre();
        boolean identificationBelongsToAnotherCliente = clienteRepository
                .findByIdentificacion(command.identificacion())
                .filter(found -> !Objects.equals(found.getId(), id))
                .isPresent();

        if (identificationBelongsToAnotherCliente) {
            throw new ClienteYaExisteException();
        }

        cliente.updatePersonalData(
                command.nombre(),
                command.genero(),
                command.edad(),
                command.identificacion(),
                command.direccion(),
                command.telefono());

        if (command.contrasena() != null && !command.contrasena().isBlank()) {
            cliente.updatePasswordHash(passwordHasher.hash(command.contrasena()));
        }

        Cliente updated = clienteRepository.save(cliente);
        if (!Objects.equals(previousName, updated.getNombre())) {
            publishEvent(updated, "ACTUALIZADO");
        }
        return updated;
    }

    public Cliente patchCliente(Long id, ActualizarClienteParcialCommand command) {
        Cliente cliente = getClienteById(id);

        String previousName = cliente.getNombre();
        String nombre = command.nombre() == null ? cliente.getNombre() : command.nombre();
        String genero = command.genero() == null ? cliente.getGenero() : command.genero();
        int edad = command.edad() == null ? cliente.getEdad() : command.edad();
        String identificacion = command.identificacion() == null
                ? cliente.getIdentificacion()
                : command.identificacion();
        String direccion = command.direccion() == null ? cliente.getDireccion() : command.direccion();
        String telefono = command.telefono() == null ? cliente.getTelefono() : command.telefono();

        if (command.identificacion() != null) {
            Optional<Cliente> existingClient = clienteRepository.findByIdentificacion(identificacion);
            boolean belongsToAnotherClient = existingClient.isPresent()
                    && !Objects.equals(existingClient.get().getId(), id);
            if (belongsToAnotherClient) {
                throw new ClienteYaExisteException();
            }
        }

        cliente.updatePersonalData(nombre, genero, edad, identificacion, direccion, telefono);

        if (command.contrasena() != null) {
            cliente.updatePasswordHash(passwordHasher.hash(command.contrasena()));
        }

        Cliente updated = clienteRepository.save(cliente);
        if (!Objects.equals(previousName, updated.getNombre())) {
            publishEvent(updated, "ACTUALIZADO");
        }
        return updated;
    }

    public Cliente deleteCliente(Long id) {
        Cliente cliente = clienteRepository.findByIdIncludingInactive(id)
                .orElseThrow(() -> new ClienteNoExisteException(id));
        if (!cliente.isActivo()) {
            return cliente;
        }

        cliente.markAsDeleted();
        Cliente deleted = clienteRepository.save(cliente);
        publishEvent(deleted, "ELIMINADO");
        return deleted;
    }

    private void publishEvent(Cliente cliente, String tipoEvento) {
        clienteEventPublisher.publish(new ClienteEvent(
                UUID.randomUUID(),
                cliente.getId(),
                cliente.getNombre(),
                cliente.isActivo(),
                tipoEvento,
                Instant.now()));
    }
}
