package com.pb.account.application.usecase;

import com.pb.account.application.command.ActualizarMovimientoCommand;
import com.pb.account.application.command.RegistrarMovimientoCommand;
import com.pb.account.application.exception.CuentaInactivaException;
import com.pb.account.application.exception.MontoMovimientoInvalidoException;
import com.pb.account.application.exception.MovimientoYaCorregidoException;
import com.pb.account.application.exception.SaldoNoDisponibleException;
import com.pb.account.application.port.out.ClienteProjectionRepository;
import com.pb.account.application.port.out.CuentaRepository;
import com.pb.account.application.port.out.MovimientoRepository;
import com.pb.account.domain.Cuenta;
import com.pb.account.domain.Movimiento;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovimientoUseCaseTest {

    @InjectMocks
    private MovimientoUseCase movimientoUseCase;

    @Mock
    private CuentaRepository cuentaRepository;

    @Mock
    private MovimientoRepository movimientoRepository;

    @Mock
    private ClienteProjectionRepository clienteProjectionRepository;

    @Test
    void createMovimientoAddsAPositiveValueToTheBalance() {
        Cuenta cuenta = createCuenta(true, "1000.00");
        RegistrarMovimientoCommand command = new RegistrarMovimientoCommand(
                1L, new BigDecimal("200.00"));
        when(cuentaRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(cuenta));
        when(clienteProjectionRepository.findById(3L)).thenReturn(Optional.of(createClienteProjection(true)));
        when(cuentaRepository.save(cuenta)).thenReturn(cuenta);
        when(movimientoRepository.save(any(Movimiento.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Movimiento movimiento = movimientoUseCase.createMovimiento(command);

        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("1200.00");
        assertThat(movimiento.getTipoMovimiento()).isEqualTo("DEPOSITO");
        assertThat(movimiento.getValor()).isEqualByComparingTo("200.00");
        assertThat(movimiento.getSaldo()).isEqualByComparingTo("1200.00");

        verify(cuentaRepository).save(cuenta);
        verify(movimientoRepository).save(any(Movimiento.class));
    }

    @Test
    void createMovimientoSubtractsANegativeValueFromTheBalance() {
        Cuenta cuenta = createCuenta(true, "1000.00");
        RegistrarMovimientoCommand command = new RegistrarMovimientoCommand(
                1L, new BigDecimal("-300.00"));
        when(cuentaRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(cuenta));
        when(clienteProjectionRepository.findById(3L)).thenReturn(Optional.of(createClienteProjection(true)));
        when(cuentaRepository.save(cuenta)).thenReturn(cuenta);
        when(movimientoRepository.save(any(Movimiento.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Movimiento movimiento = movimientoUseCase.createMovimiento(command);

        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("700.00");
        assertThat(movimiento.getTipoMovimiento()).isEqualTo("RETIRO");
        assertThat(movimiento.getValor()).isEqualByComparingTo("-300.00");
        assertThat(movimiento.getSaldo()).isEqualByComparingTo("700.00");
    }

    @Test
    void createMovimientoRejectsAValueThatWouldMakeTheBalanceNegative() {
        Cuenta cuenta = createCuenta(true, "100.00");
        when(cuentaRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(cuenta));
        when(clienteProjectionRepository.findById(3L)).thenReturn(Optional.of(createClienteProjection(true)));

        assertThrows(SaldoNoDisponibleException.class, () -> movimientoUseCase.createMovimiento(
                new RegistrarMovimientoCommand(1L, new BigDecimal("-150.00"))));

        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("100.00");

        verify(cuentaRepository, never()).save(any(Cuenta.class));
        verify(movimientoRepository, never()).save(any(Movimiento.class));
    }

    @Test
    void createMovimientoRejectsZeroValue() {
        assertThrows(MontoMovimientoInvalidoException.class, () -> movimientoUseCase.createMovimiento(
                new RegistrarMovimientoCommand(1L, BigDecimal.ZERO)));

        verify(cuentaRepository, never()).findByIdForUpdate(1L);
    }

    @Test
    void createMovimientoRejectsANullValue() {
        assertThrows(MontoMovimientoInvalidoException.class, () -> movimientoUseCase.createMovimiento(
                new RegistrarMovimientoCommand(1L, null)));

        verify(cuentaRepository, never()).findByIdForUpdate(1L);
    }

    @Test
    void updateMovimientoRejectsANullValue() {
        assertThrows(MontoMovimientoInvalidoException.class, () -> movimientoUseCase.updateMovimiento(
                5L, new ActualizarMovimientoCommand(null)));

        verify(movimientoRepository, never()).findByIdForUpdate(5L);
    }

    @Test
    void createMovimientoRejectsAnInactiveCuenta() {
        Cuenta cuenta = createCuenta(false, "100.00");
        when(cuentaRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(cuenta));

        assertThrows(CuentaInactivaException.class, () -> movimientoUseCase.createMovimiento(
                new RegistrarMovimientoCommand(1L, new BigDecimal("10.00"))));

        verify(movimientoRepository, never()).save(any(Movimiento.class));
    }

    @Test
    void updateMovimientoReversesTheOriginalValueAndSavesTheCorrection() {
        Cuenta cuenta = createCuenta(true, "150.00");
        Movimiento original = new Movimiento(5L, 1L, null, "DEPOSITO",
                new BigDecimal("100.00"), new BigDecimal("150.00"), null);
        when(movimientoRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(original));
        when(movimientoRepository.findByMovimientoRelacionadoId(5L)).thenReturn(List.of());
        when(cuentaRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(cuenta));
        when(clienteProjectionRepository.findById(3L)).thenReturn(Optional.of(createClienteProjection(true)));
        when(cuentaRepository.save(cuenta)).thenReturn(cuenta);
        when(movimientoRepository.save(any(Movimiento.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Movimiento corrected = movimientoUseCase.updateMovimiento(
                5L, new ActualizarMovimientoCommand(new BigDecimal("-30.00")));

        assertThat(cuenta.getSaldoDisponible()).isEqualByComparingTo("20.00");
        assertThat(corrected.getTipoMovimiento()).isEqualTo("RETIRO");
        assertThat(corrected.getValor()).isEqualByComparingTo("-30.00");
        assertThat(corrected.getSaldo()).isEqualByComparingTo("20.00");

        verify(movimientoRepository, times(2)).save(any(Movimiento.class));
    }

    @Test
    void updateMovimientoRejectsAnAlreadyCorrectedMovement() {
        Movimiento original = new Movimiento(5L, 1L, null, "DEPOSITO",
                new BigDecimal("100.00"), new BigDecimal("150.00"), null);
        when(movimientoRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(original));
        when(movimientoRepository.findByMovimientoRelacionadoId(5L))
                .thenReturn(List.of(new Movimiento(6L, 1L, null, "REVERSO",
                        new BigDecimal("-100.00"), new BigDecimal("50.00"), 5L)));

        assertThrows(MovimientoYaCorregidoException.class, () -> movimientoUseCase.updateMovimiento(
                5L, new ActualizarMovimientoCommand(new BigDecimal("80.00"))));

        verify(cuentaRepository, never()).findByIdForUpdate(1L);
        verify(movimientoRepository, never()).save(any(Movimiento.class));
    }

    private Cuenta createCuenta(boolean estado, String saldoDisponible) {
        return new Cuenta(
                1L,
                "478758",
                "Ahorros",
                new BigDecimal("1000.00"),
                new BigDecimal(saldoDisponible),
                estado,
                3L);
    }

    private ClienteProjectionRepository.ClienteProjection createClienteProjection(boolean activo) {
        return new ClienteProjectionRepository.ClienteProjection(
                3L,
                "Ana Perez",
                activo);
    }
}
