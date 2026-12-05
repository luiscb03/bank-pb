package com.pb.customer.application.usecase;

import com.pb.customer.application.command.ActualizarClienteCommand;
import com.pb.customer.application.command.CrearClienteCommand;
import com.pb.customer.application.event.ClienteEvent;
import com.pb.customer.application.exception.ClienteNoExisteException;
import com.pb.customer.application.exception.ClienteYaExisteException;
import com.pb.customer.application.port.out.ClienteEventPublisher;
import com.pb.customer.application.port.out.ClienteRepository;
import com.pb.customer.application.port.out.PasswordHasher;
import com.pb.customer.domain.Cliente;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.argThat;

@ExtendWith(MockitoExtension.class)
class ClienteUseCaseTest {

    @InjectMocks
    private ClienteUseCase clienteUseCase;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private PasswordHasher passwordHasher;

    @Mock
    private ClienteEventPublisher clienteEventPublisher;

    @Test
    void createClienteWhenIdentificationAlreadyExists() {
        CrearClienteCommand command = createCommand();

        when(clienteRepository.findByIdentificacion(command.identificacion()))
                .thenReturn(Optional.of(createCliente(1L)));

        assertThrows(ClienteYaExisteException.class, () -> clienteUseCase.createCliente(command));

        verify(clienteRepository).findByIdentificacion(command.identificacion());
        verify(passwordHasher, never()).hash(anyString());
        verify(clienteEventPublisher, never()).publish(any(ClienteEvent.class));
        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    @Test
    void createClienteWhenIdentificationDoesNotExist() {
        CrearClienteCommand command = createCommand();
        String passwordHash = "bcrypt-hash";

        when(clienteRepository.findByIdentificacion(command.identificacion()))
                .thenReturn(Optional.empty());
        when(passwordHasher.hash(command.contrasena())).thenReturn(passwordHash);
        when(clienteRepository.save(any(Cliente.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Cliente created = clienteUseCase.createCliente(command);

        assertThat(created.getId()).isNull();
        assertThat(created.getNombre()).isEqualTo(command.nombre());
        assertThat(created.getIdentificacion()).isEqualTo(command.identificacion());
        assertThat(created.getContrasenaHash()).isEqualTo(passwordHash);
        assertThat(created.getContrasenaHash()).isNotEqualTo(command.contrasena());
        assertThat(created.isActivo()).isTrue();

        verify(clienteRepository).findByIdentificacion(command.identificacion());
        verify(passwordHasher).hash(command.contrasena());
        verify(clienteRepository).save(any(Cliente.class));
        verify(clienteEventPublisher).publish(argThat(event ->
                Objects.equals(event.clienteId(), created.getId())
                        && event.tipoEvento().equals("CREADO")
                        && event.activo()));
    }

    @Test
    void getClienteByIdReturnsTheRequestedCliente() {
        Cliente cliente = createCliente(1L);
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));

        Cliente found = clienteUseCase.getClienteById(1L);

        assertThat(found).isSameAs(cliente);
    }

    @Test
    void getClienteByIdThrowsWhenClienteDoesNotExist() {
        when(clienteRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ClienteNoExisteException.class, () -> clienteUseCase.getClienteById(1L));
    }

    @Test
    void getAllClientesReturnsRepositoryResults() {
        List<Cliente> clientes = List.of(createCliente(1L), createCliente(2L));
        when(clienteRepository.findAll()).thenReturn(clientes);

        assertThat(clienteUseCase.getAllClientes()).containsExactlyElementsOf(clientes);
    }

    @Test
    void updateClienteUpdatesDataAndHashesNewPassword() {
        Cliente cliente = createCliente(1L);
        ActualizarClienteCommand command = new ActualizarClienteCommand(
                "Ana Perez Updated",
                "Female",
                31,
                "ID-123",
                "New address",
                "0991234567",
                "new-password");

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(clienteRepository.findByIdentificacion(command.identificacion()))
                .thenReturn(Optional.of(cliente));
        when(passwordHasher.hash(command.contrasena())).thenReturn("new-bcrypt-hash");
        when(clienteRepository.save(any(Cliente.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Cliente updated = clienteUseCase.updateCliente(1L, command);

        assertThat(updated.getNombre()).isEqualTo("Ana Perez Updated");
        assertThat(updated.getEdad()).isEqualTo(31);
        assertThat(updated.getDireccion()).isEqualTo("New address");
        assertThat(updated.getContrasenaHash()).isEqualTo("new-bcrypt-hash");

        verify(clienteRepository).save(cliente);
        verify(passwordHasher).hash(command.contrasena());
        verify(clienteEventPublisher).publish(argThat(event ->
                event.tipoEvento().equals("ACTUALIZADO") && event.nombre().equals("Ana Perez Updated")));
    }

    @Test
    void updateClienteDoesNotPublishEventWhenNameDoesNotChange() {
        Cliente cliente = createCliente(1L);
        ActualizarClienteCommand command = new ActualizarClienteCommand(
                "Ana Perez",
                "Female",
                30,
                "ID-123",
                "Updated address",
                "0991234567",
                null);

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(clienteRepository.findByIdentificacion(command.identificacion()))
                .thenReturn(Optional.of(cliente));
        when(clienteRepository.save(any(Cliente.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        clienteUseCase.updateCliente(1L, command);

        verify(clienteRepository).save(cliente);
        verify(clienteEventPublisher, never()).publish(any(ClienteEvent.class));
    }

    @Test
    void updateClienteRejectsIdentificationUsedByAnotherCliente() {
        ActualizarClienteCommand command = new ActualizarClienteCommand(
                "Ana Perez",
                "Female",
                30,
                "ID-456",
                "Los lamentos",
                "0991234567",
                null);

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(createCliente(1L)));
        when(clienteRepository.findByIdentificacion(command.identificacion()))
                .thenReturn(Optional.of(createCliente(2L)));

        assertThrows(ClienteYaExisteException.class, () -> clienteUseCase.updateCliente(1L, command));
        verify(clienteRepository, never()).save(any(Cliente.class));
        verify(passwordHasher, never()).hash(anyString());
    }

    @Test
    void updateClienteRejectsDeletedCliente() {
        when(clienteRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ClienteNoExisteException.class,
                () -> clienteUseCase.updateCliente(1L, new ActualizarClienteCommand(
                        "Ana Perez",
                        "Female",
                        30,
                        "ID-123",
                        "Los lamentos",
                        "0991234567",
                        null)));

        verify(clienteRepository, never()).save(any(Cliente.class));
        verify(clienteEventPublisher, never()).publish(any(ClienteEvent.class));
    }

    @Test
    void deleteClienteMarksItAsDeleted() {
        Cliente cliente = createCliente(1L);
        when(clienteRepository.findByIdIncludingInactive(1L)).thenReturn(Optional.of(cliente));
        when(clienteRepository.save(cliente)).thenReturn(cliente);

        Cliente deleted = clienteUseCase.deleteCliente(1L);

        assertThat(deleted.isActivo()).isFalse();
        verify(clienteRepository).save(cliente);
        verify(clienteEventPublisher).publish(argThat(event ->
                event.tipoEvento().equals("ELIMINADO") && !event.activo()));
    }

    @Test
    void deleteClienteDoesNotPublishTheEventAgainWhenAlreadyDeleted() {
        Cliente cliente = new Cliente(
                1L,
                "Ana Perez",
                "Female",
                30,
                "ID-123",
                "Los lamentos",
                "0991234567",
                "existing-hash",
                false);
        when(clienteRepository.findByIdIncludingInactive(1L)).thenReturn(Optional.of(cliente));

        Cliente deleted = clienteUseCase.deleteCliente(1L);

        assertThat(deleted.isActivo()).isFalse();
        verify(clienteRepository, never()).save(any(Cliente.class));
        verify(clienteEventPublisher, never()).publish(any(ClienteEvent.class));
    }

    private Cliente createCliente(Long id) {
        return new Cliente(
                id,
                "Ana Perez",
                "Female",
                30,
                "ID-123",
                "Los lamentos",
                "0991234567",
                "existing-hash",
                true);
    }

    private CrearClienteCommand createCommand() {
        return new CrearClienteCommand(
                "Ana Perez",
                "Female",
                30,
                "ID-123",
                "Los lamentos",
                "0991234567",
                "sample-password");
    }

}
