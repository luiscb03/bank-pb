package com.pb.account.application.usecase;

import com.pb.account.application.command.ActualizarMovimientoCommand;
import com.pb.account.application.command.RegistrarMovimientoCommand;
import com.pb.account.application.exception.ClienteNoDisponibleException;
import com.pb.account.application.exception.CuentaInactivaException;
import com.pb.account.application.exception.CuentaNoExisteException;
import com.pb.account.application.exception.MontoMovimientoInvalidoException;
import com.pb.account.application.exception.MovimientoNoExisteException;
import com.pb.account.application.exception.MovimientoYaCorregidoException;
import com.pb.account.application.exception.SaldoNoDisponibleException;
import com.pb.account.application.port.out.ClienteProjectionRepository;
import com.pb.account.application.port.out.CuentaRepository;
import com.pb.account.application.port.out.MovimientoRepository;
import com.pb.account.domain.Cuenta;
import com.pb.account.domain.Movimiento;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RequiredArgsConstructor
public class MovimientoUseCase {

    private final CuentaRepository cuentaRepository;
    private final MovimientoRepository movimientoRepository;
    private final ClienteProjectionRepository clienteProjectionRepository;

    @Transactional
    public Movimiento createMovimiento(RegistrarMovimientoCommand command) {
        if (command.valor() == null || command.valor().compareTo(BigDecimal.ZERO) == 0) {
            throw new MontoMovimientoInvalidoException();
        }

        Cuenta cuenta = cuentaRepository.findByIdForUpdate(command.cuentaId())
                .orElseThrow(() -> new CuentaNoExisteException(command.cuentaId()));
        validateAccountIsOperational(cuenta);

        BigDecimal nuevoSaldo = cuenta.getSaldoDisponible().add(command.valor());
        if (nuevoSaldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new SaldoNoDisponibleException();
        }

        cuenta.updateSaldoDisponible(nuevoSaldo);
        cuentaRepository.save(cuenta);

        Movimiento movimiento = new Movimiento(
                null,
                cuenta.getId(),
                LocalDateTime.now(),
                tipoMovimiento(command.valor()),
                command.valor(),
                nuevoSaldo,
                null);
        return movimientoRepository.save(movimiento);
    }

    public Movimiento getMovimientoById(Long id) {
        return movimientoRepository.findById(id)
                .orElseThrow(() -> new MovimientoNoExisteException(id));
    }

    public List<Movimiento> getMovimientosByCuentaId(Long cuentaId) {
        cuentaRepository.findById(cuentaId)
                .orElseThrow(() -> new CuentaNoExisteException(cuentaId));
        return movimientoRepository.findByCuentaId(cuentaId);
    }

    @Transactional
    public Movimiento updateMovimiento(Long id, ActualizarMovimientoCommand command) {
        if (command.valor() == null || command.valor().compareTo(BigDecimal.ZERO) == 0) {
            throw new MontoMovimientoInvalidoException();
        }

        Movimiento original = movimientoRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new MovimientoNoExisteException(id));
        boolean yaCorregido = original.getMovimientoRelacionadoId() != null
                || !movimientoRepository.findByMovimientoRelacionadoId(id).isEmpty();
        if (yaCorregido) {
            throw new MovimientoYaCorregidoException();
        }

        Cuenta cuenta = cuentaRepository.findByIdForUpdate(original.getCuentaId())
                .orElseThrow(() -> new CuentaNoExisteException(original.getCuentaId()));
        validateAccountIsOperational(cuenta);

        BigDecimal saldoReversado = cuenta.getSaldoDisponible().subtract(original.getValor());
        if (saldoReversado.compareTo(BigDecimal.ZERO) < 0) {
            throw new SaldoNoDisponibleException();
        }

        BigDecimal saldoFinal = saldoReversado.add(command.valor());
        if (saldoFinal.compareTo(BigDecimal.ZERO) < 0) {
            throw new SaldoNoDisponibleException();
        }

        cuenta.updateSaldoDisponible(saldoFinal);
        cuentaRepository.save(cuenta);

        movimientoRepository.save(new Movimiento(null, cuenta.getId(), LocalDateTime.now(), "REVERSO",
                original.getValor().negate(), saldoReversado, id));

        Movimiento corregido = new Movimiento(null, cuenta.getId(), LocalDateTime.now(),
                tipoMovimiento(command.valor()), command.valor(), saldoFinal, id);
        return movimientoRepository.save(corregido);
    }

    private String tipoMovimiento(BigDecimal valor) {
        return valor.signum() > 0 ? "DEPOSITO" : "RETIRO";
    }

    private void validateAccountIsOperational(Cuenta cuenta) {
        if (!cuenta.isEstado()) {
            throw new CuentaInactivaException();
        }

        boolean clienteActivo = clienteProjectionRepository.findById(cuenta.getClienteId())
                .filter(ClienteProjectionRepository.ClienteProjection::activo)
                .isPresent();

        if (!clienteActivo) {
            throw new ClienteNoDisponibleException();
        }

    }
}
