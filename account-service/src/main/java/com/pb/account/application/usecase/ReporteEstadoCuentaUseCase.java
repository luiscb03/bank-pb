package com.pb.account.application.usecase;

import com.pb.account.application.command.ReporteEstadoCuentaCommand;
import com.pb.account.application.exception.ClienteNoDisponibleException;
import com.pb.account.application.exception.RangoFechasInvalidoException;
import com.pb.account.application.port.out.ClienteProjectionRepository;
import com.pb.account.application.port.out.CuentaRepository;
import com.pb.account.application.port.out.MovimientoRepository;
import com.pb.account.application.result.CuentaEstadoDTO;
import com.pb.account.application.result.MovimientoEstadoDTO;
import com.pb.account.application.result.ReporteEstadoCuentaDTO;
import com.pb.account.domain.Cuenta;
import com.pb.account.domain.Movimiento;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class ReporteEstadoCuentaUseCase {

    private final ClienteProjectionRepository clienteProjectionRepository;
    private final CuentaRepository cuentaRepository;
    private final MovimientoRepository movimientoRepository;

    public ReporteEstadoCuentaDTO generar(ReporteEstadoCuentaCommand command) {
        if (command.fechaInicio() == null || command.fechaFin() == null
                || command.fechaInicio().isAfter(command.fechaFin())) {
            throw new RangoFechasInvalidoException();
        }

        ClienteProjectionRepository.ClienteProjection cliente = clienteProjectionRepository
                .findById(command.clienteId())
                .orElseThrow(ClienteNoDisponibleException::new);

        List<Cuenta> cuentas = cuentaRepository.findByClienteId(command.clienteId());

        List<CuentaEstadoDTO> cuentasDTO = new ArrayList<>();
        Map<Long, Cuenta> cuentasPorId = new HashMap<>();
        List<Long> cuentaIds = new ArrayList<>();

        for (Cuenta cuenta : cuentas) {
            CuentaEstadoDTO cuentaDTO = new CuentaEstadoDTO(
                    cuenta.getId(),
                    cuenta.getNumeroCuenta(),
                    cuenta.getTipoCuenta(),
                    cuenta.getSaldoInicial(),
                    cuenta.getSaldoDisponible(),
                    cuenta.isEstado());
            cuentasDTO.add(cuentaDTO);
            cuentasPorId.put(cuenta.getId(), cuenta);
            cuentaIds.add(cuenta.getId());
        }

        List<Movimiento> movimientos = cuentaIds.isEmpty()
                ? List.of()
                : movimientoRepository.findByCuentaIdInAndFechaGreaterThanEqualAndFechaLessThan(
                        cuentaIds,
                        command.fechaInicio().atStartOfDay(),
                        command.fechaFin().plusDays(1).atStartOfDay());

        List<MovimientoEstadoDTO> movimientosDTO = new ArrayList<>();

        for (Movimiento movimiento : movimientos) {
            Cuenta cuenta = cuentasPorId.get(movimiento.getCuentaId());
            MovimientoEstadoDTO movimientoDTO = new MovimientoEstadoDTO(
                    movimiento.getFecha(),
                    cliente.nombre(),
                    cuenta.getNumeroCuenta(),
                    cuenta.getTipoCuenta(),
                    cuenta.getSaldoInicial(),
                    cuenta.isEstado(),
                    movimiento.getTipoMovimiento(),
                    movimiento.getValor(),
                    movimiento.getSaldo());
            movimientosDTO.add(movimientoDTO);
        }
        movimientosDTO.sort(Comparator.comparing(MovimientoEstadoDTO::fecha));

        return new ReporteEstadoCuentaDTO(
                cliente.id(),
                cliente.nombre(),
                command.fechaInicio(),
                command.fechaFin(),
                cuentasDTO,
                movimientosDTO);
    }
}
