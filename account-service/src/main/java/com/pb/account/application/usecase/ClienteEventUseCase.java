package com.pb.account.application.usecase;

import com.pb.account.application.command.ProcesarClienteEventCommand;
import com.pb.account.application.port.out.ClienteProjectionRepository;
import com.pb.account.application.port.out.CuentaRepository;
import com.pb.account.domain.Cuenta;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RequiredArgsConstructor
public class ClienteEventUseCase {

    private final ClienteProjectionRepository clienteProjectionRepository;
    private final CuentaRepository cuentaRepository;

    @Transactional
    public void processClienteEvent(ProcesarClienteEventCommand command) {
        String tipoEvento = command.tipoEvento();

        boolean clienteActivo = switch (tipoEvento) {
            case "CREADO", "ACTUALIZADO" -> command.activo();
            case "ELIMINADO" -> false;
            default -> throw new IllegalArgumentException("Tipo de evento de cliente no soportado");
        };

        ClienteProjectionRepository.ClienteProjection existing = clienteProjectionRepository
                .findById(command.clienteId())
                .orElse(null);

        if (existing != null && !existing.activo() && !"ELIMINADO".equals(tipoEvento)) {
            return;
        }

        ClienteProjectionRepository.ClienteProjection clienteProjection =
                new ClienteProjectionRepository.ClienteProjection(
                        command.clienteId(), command.nombre(), clienteActivo);
        clienteProjectionRepository.save(clienteProjection);

        if (!clienteActivo) {
            List<Cuenta> cuentas = cuentaRepository.findByClienteId(command.clienteId());
            for (Cuenta cuenta : cuentas) {
                if (cuenta.isEstado()) {
                    cuenta.markAsInactive();
                    cuentaRepository.save(cuenta);
                }
            }
        }

    }

}
