package com.pb.account.application.usecase;

import com.pb.account.application.command.ProcesarClienteEventCommand;
import com.pb.account.application.port.out.ClienteProjectionRepository;
import com.pb.account.application.port.out.CuentaRepository;
import com.pb.account.domain.Cuenta;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClienteEventUseCaseTest {

    @InjectMocks
    private ClienteEventUseCase clienteEventUseCase;

    @Mock
    private ClienteProjectionRepository clienteProjectionRepository;

    @Mock
    private CuentaRepository cuentaRepository;

    @Test
    void processClienteCreatedEventSavesTheProjection() {
        ProcesarClienteEventCommand command = createCommand("CREADO", true);
        when(clienteProjectionRepository.findById(3L)).thenReturn(Optional.empty());

        clienteEventUseCase.processClienteEvent(command);

        verify(clienteProjectionRepository).save(new ClienteProjectionRepository.ClienteProjection(
                3L, "Ana Perez", true));
        verify(cuentaRepository, never()).findByClienteId(3L);
    }

    @Test
    void processClienteDeletedEventDeactivatesActiveCuentas() {
        Cuenta active = createCuenta(1L, true);
        Cuenta inactive = createCuenta(2L, false);
        when(clienteProjectionRepository.findById(3L)).thenReturn(Optional.empty());
        when(cuentaRepository.findByClienteId(3L)).thenReturn(List.of(active, inactive));

        clienteEventUseCase.processClienteEvent(createCommand("ELIMINADO", false));

        assertThat(active.isEstado()).isFalse();
        assertThat(inactive.isEstado()).isFalse();
        verify(cuentaRepository).save(active);
        verify(cuentaRepository, never()).save(inactive);
    }

    @Test
    void processClienteEventDoesNotReactivateADeletedProjection() {
        when(clienteProjectionRepository.findById(3L)).thenReturn(Optional.of(createClienteProjection(false)));

        clienteEventUseCase.processClienteEvent(createCommand("ACTUALIZADO", true));

        verify(clienteProjectionRepository, never()).save(
                createClienteProjection(true));
        verify(cuentaRepository, never()).findByClienteId(3L);
    }

    @Test
    void processClienteEventRejectsAnUnsupportedType() {
        assertThrows(IllegalArgumentException.class, () -> clienteEventUseCase.processClienteEvent(
                createCommand("DESCONOCIDO", true)));

        verify(clienteProjectionRepository, never()).save(
                createClienteProjection(true));
    }

    private Cuenta createCuenta(Long id, boolean estado) {
        return new Cuenta(
                id,
                "47875" + id,
                "Ahorros",
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                estado,
                3L);
    }

    private ProcesarClienteEventCommand createCommand(String tipoEvento, boolean activo) {
        return new ProcesarClienteEventCommand(3L, "Ana Perez", activo, tipoEvento);
    }

    private ClienteProjectionRepository.ClienteProjection createClienteProjection(boolean activo) {
        return new ClienteProjectionRepository.ClienteProjection(3L, "Ana Perez", activo);
    }
}
