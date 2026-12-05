package com.pb.account.application.usecase;

import com.pb.account.application.command.ActualizarCuentaCommand;
import com.pb.account.application.command.CrearCuentaCommand;
import com.pb.account.application.exception.ClienteNoDisponibleException;
import com.pb.account.application.exception.CuentaNoExisteException;
import com.pb.account.application.exception.CuentaYaExisteException;
import com.pb.account.application.exception.SaldoInicialInvalidoException;
import com.pb.account.application.port.out.ClienteProjectionRepository;
import com.pb.account.application.port.out.CuentaRepository;
import com.pb.account.domain.Cuenta;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class CuentaUseCase {

    private final CuentaRepository cuentaRepository;
    private final ClienteProjectionRepository clienteProjectionRepository;

    public Cuenta createCuenta(CrearCuentaCommand command) {

        if (command.saldoInicial() == null || command.saldoInicial().signum() < 0) {
            throw new SaldoInicialInvalidoException();
        }

        if (!isClienteActivo(command.clienteId())) {
            throw new ClienteNoDisponibleException();
        }

        Optional<Cuenta> cuentaExisting = cuentaRepository.findByNumeroCuenta(command.numeroCuenta());
        if (cuentaExisting.isPresent()) {
            throw new CuentaYaExisteException();
        }

        Cuenta cuenta = new Cuenta(null, command.numeroCuenta(), command.tipoCuenta(),
                command.saldoInicial(), command.saldoInicial(), true, command.clienteId());
        return cuentaRepository.save(cuenta);
    }

    public Cuenta getCuentaById(Long id) {
        return cuentaRepository.findById(id)
                .orElseThrow(() -> new CuentaNoExisteException(id));
    }

    public List<Cuenta> getCuentasByClienteId(Long clienteId) {
        clienteProjectionRepository.findById(clienteId)
                .orElseThrow(ClienteNoDisponibleException::new);
        return cuentaRepository.findByClienteId(clienteId);
    }

    @Transactional
    public Cuenta updateCuenta(Long id, ActualizarCuentaCommand command) {
        Cuenta cuenta = cuentaRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new CuentaNoExisteException(id));
        if (command.estado() && !isClienteActivo(cuenta.getClienteId())) {
            throw new ClienteNoDisponibleException();
        }

        cuenta.update(command.tipoCuenta(), command.estado());
        return cuentaRepository.save(cuenta);

    }

    private boolean isClienteActivo(Long clienteId) {
        return clienteProjectionRepository.findById(clienteId)
                .filter(ClienteProjectionRepository.ClienteProjection::activo)
                .isPresent();
    }
}
