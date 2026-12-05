package com.pb.account.application.usecase;

import com.pb.account.application.command.ActualizarCuentaCommand;
import com.pb.account.application.command.CrearCuentaCommand;
import com.pb.account.application.exception.ClienteNoDisponibleException;
import com.pb.account.application.exception.CuentaYaExisteException;
import com.pb.account.application.exception.SaldoInicialInvalidoException;
import com.pb.account.application.port.out.ClienteProjectionRepository;
import com.pb.account.application.port.out.CuentaRepository;
import com.pb.account.domain.Cuenta;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CuentaUseCaseTest {

    @InjectMocks
    private CuentaUseCase cuentaUseCase;

    @Mock
    private CuentaRepository cuentaRepository;

    @Mock
    private ClienteProjectionRepository clienteProjectionRepository;

    @Test
    void createCuentaStartsAsActive() {
        CrearCuentaCommand command = createCommand();
        when(clienteProjectionRepository.findById(command.clienteId()))
                .thenReturn(Optional.of(createClienteProjection(true)));
        when(cuentaRepository.findByNumeroCuenta(command.numeroCuenta())).thenReturn(Optional.empty());
        when(cuentaRepository.save(any(Cuenta.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Cuenta created = cuentaUseCase.createCuenta(command);

        assertThat(created.getNumeroCuenta()).isEqualTo(command.numeroCuenta());
        assertThat(created.getSaldoInicial()).isEqualByComparingTo("100.00");
        assertThat(created.getSaldoDisponible()).isEqualByComparingTo("100.00");
        assertThat(created.isEstado()).isTrue();

        verify(cuentaRepository).save(any(Cuenta.class));
    }

    @Test
    void createCuentaRejectsAnExistingNumber() {
        CrearCuentaCommand command = createCommand();
        when(clienteProjectionRepository.findById(command.clienteId()))
                .thenReturn(Optional.of(createClienteProjection(true)));
        when(cuentaRepository.findByNumeroCuenta(command.numeroCuenta()))
                .thenReturn(Optional.of(createCuenta(2L, true, "0.00")));

        assertThrows(CuentaYaExisteException.class, () -> cuentaUseCase.createCuenta(command));

        verify(cuentaRepository, never()).save(any(Cuenta.class));
    }

    @Test
    void createCuentaRejectsAnInactiveCliente() {
        CrearCuentaCommand command = createCommand();
        when(clienteProjectionRepository.findById(command.clienteId()))
                .thenReturn(Optional.of(createClienteProjection(false)));

        assertThrows(ClienteNoDisponibleException.class, () -> cuentaUseCase.createCuenta(command));

        verify(cuentaRepository, never()).findByNumeroCuenta(command.numeroCuenta());
        verify(cuentaRepository, never()).save(any(Cuenta.class));
    }

    @Test
    void createCuentaRejectsANegativeInitialBalance() {
        CrearCuentaCommand command = new CrearCuentaCommand(
                3L, "478758", "Ahorros", new BigDecimal("-1.00"));

        assertThrows(SaldoInicialInvalidoException.class, () -> cuentaUseCase.createCuenta(command));

        verify(clienteProjectionRepository, never()).findById(3L);
        verify(cuentaRepository, never()).save(any(Cuenta.class));
    }

    @Test
    void createCuentaRejectsANullInitialBalance() {
        CrearCuentaCommand command = new CrearCuentaCommand(
                3L, "478758", "Ahorros", null);

        assertThrows(SaldoInicialInvalidoException.class, () -> cuentaUseCase.createCuenta(command));

        verify(clienteProjectionRepository, never()).findById(3L);
        verify(cuentaRepository, never()).save(any(Cuenta.class));
    }

    @Test
    void updateCuentaCanDeactivateTheCuenta() {
        Cuenta cuenta = createCuenta(1L, true, "50.00");
        when(cuentaRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(cuenta));
        when(cuentaRepository.save(cuenta)).thenReturn(cuenta);

        Cuenta updated = cuentaUseCase.updateCuenta(
                1L, new ActualizarCuentaCommand("Ahorros", false));

        assertThat(updated.isEstado()).isFalse();
        verify(cuentaRepository).save(cuenta);
    }

    @Test
    void updateCuentaReactivatesAnInactiveCuentaForAnActiveCliente() {
        Cuenta cuenta = createCuenta(1L, false, "50.00");
        when(cuentaRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(cuenta));
        when(clienteProjectionRepository.findById(3L)).thenReturn(Optional.of(createClienteProjection(true)));
        when(cuentaRepository.save(cuenta)).thenReturn(cuenta);

        Cuenta updated = cuentaUseCase.updateCuenta(
                1L, new ActualizarCuentaCommand("Ahorros", true));

        assertThat(updated.isEstado()).isTrue();

        verify(cuentaRepository).save(cuenta);
    }

    private Cuenta createCuenta(Long id, boolean estado, String saldoDisponible) {
        return new Cuenta(
                id,
                "478758",
                "Ahorros",
                new BigDecimal("100.00"),
                new BigDecimal(saldoDisponible),
                estado,
                3L);
    }

    private CrearCuentaCommand createCommand() {
        return new CrearCuentaCommand(
                3L,
                "478758",
                "Ahorros",
                new BigDecimal("100.00"));
    }

    private ClienteProjectionRepository.ClienteProjection createClienteProjection(boolean activo) {
        return new ClienteProjectionRepository.ClienteProjection(
                3L,
                "Ana Perez",
                activo);
    }
}
