package com.pb.account.application.usecase;

import com.pb.account.application.command.ReporteEstadoCuentaCommand;
import com.pb.account.application.exception.ClienteNoDisponibleException;
import com.pb.account.application.exception.RangoFechasInvalidoException;
import com.pb.account.application.port.out.ClienteProjectionRepository;
import com.pb.account.application.port.out.CuentaRepository;
import com.pb.account.application.port.out.MovimientoRepository;
import com.pb.account.application.result.MovimientoEstadoDTO;
import com.pb.account.application.result.ReporteEstadoCuentaDTO;
import com.pb.account.domain.Cuenta;
import com.pb.account.domain.Movimiento;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReporteEstadoCuentaUseCaseTest {

    @InjectMocks
    private ReporteEstadoCuentaUseCase reporteEstadoCuentaUseCase;

    @Mock
    private ClienteProjectionRepository clienteProjectionRepository;

    @Mock
    private CuentaRepository cuentaRepository;

    @Mock
    private MovimientoRepository movimientoRepository;

    @Test
    void generarReturnsCuentasAndMovimientosInDateOrder() {
        LocalDate fechaInicio = LocalDate.of(2026, 1, 1);
        LocalDate fechaFin = LocalDate.of(2026, 1, 31);
        Cuenta cuenta = new Cuenta(1L, "478758", "Ahorros", new BigDecimal("200.00"),
                new BigDecimal("250.00"), true, 3L);
        Movimiento latest = new Movimiento(2L, 1L, LocalDateTime.of(2026, 1, 20, 10, 0),
                "RETIRO", new BigDecimal("-50.00"), new BigDecimal("250.00"), null);
        Movimiento first = new Movimiento(1L, 1L, LocalDateTime.of(2026, 1, 5, 9, 0),
                "DEPOSITO", new BigDecimal("100.00"), new BigDecimal("300.00"), null);

        when(clienteProjectionRepository.findById(3L)).thenReturn(Optional.of(
                new ClienteProjectionRepository.ClienteProjection(3L, "Ana Perez", true)));
        when(cuentaRepository.findByClienteId(3L)).thenReturn(List.of(cuenta));
        when(movimientoRepository.findByCuentaIdInAndFechaGreaterThanEqualAndFechaLessThan(
                List.of(1L), fechaInicio.atStartOfDay(), fechaFin.plusDays(1).atStartOfDay()))
                .thenReturn(List.of(latest, first));

        ReporteEstadoCuentaDTO reporte = reporteEstadoCuentaUseCase.generar(
                new ReporteEstadoCuentaCommand(3L, fechaInicio, fechaFin));

        assertThat(reporte.clienteId()).isEqualTo(3L);
        assertThat(reporte.cliente()).isEqualTo("Ana Perez");
        assertThat(reporte.cuentas()).hasSize(1);
        assertThat(reporte.cuentas().get(0).estado()).isTrue();
        assertThat(reporte.movimientos()).extracting(MovimientoEstadoDTO::fecha).containsExactly(
                first.getFecha(), latest.getFecha());
        assertThat(reporte.movimientos().get(0).tipoMovimiento()).isEqualTo("DEPOSITO");
    }

    @Test
    void generarRejectsAnInvalidDateRange() {
        LocalDate fechaInicio = LocalDate.of(2026, 1, 31);
        LocalDate fechaFin = LocalDate.of(2026, 1, 1);

        assertThrows(RangoFechasInvalidoException.class, () -> reporteEstadoCuentaUseCase.generar(
                new ReporteEstadoCuentaCommand(3L, fechaInicio, fechaFin)));

        verify(clienteProjectionRepository, never()).findById(3L);
        verify(cuentaRepository, never()).findByClienteId(3L);
    }

    @Test
    void generarRejectsAClienteThatDoesNotExist() {
        when(clienteProjectionRepository.findById(3L)).thenReturn(Optional.empty());

        assertThrows(ClienteNoDisponibleException.class, () -> reporteEstadoCuentaUseCase.generar(
                new ReporteEstadoCuentaCommand(3L,
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2026, 1, 31))));

        verify(cuentaRepository, never()).findByClienteId(3L);
    }
}
