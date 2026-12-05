package com.pb.account.presentation.controller;

import com.pb.account.application.command.ActualizarCuentaCommand;
import com.pb.account.application.command.CrearCuentaCommand;
import com.pb.account.application.usecase.CuentaUseCase;
import com.pb.account.domain.Cuenta;
import com.pb.account.presentation.dto.ActualizarCuentaRequestDTO;
import com.pb.account.presentation.dto.CrearCuentaRequestDTO;
import com.pb.account.presentation.dto.CuentaResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/cuentas")
public class CuentaController {

    private final CuentaUseCase cuentaUseCase;

    @PostMapping
    public ResponseEntity<CuentaResponseDTO> create(@Valid @RequestBody CrearCuentaRequestDTO request) {
        CrearCuentaCommand command = new CrearCuentaCommand(
                request.clienteId(),
                request.numeroCuenta(),
                request.tipoCuenta(),
                request.saldoInicial());
        Cuenta cuenta = cuentaUseCase.createCuenta(command);
        CuentaResponseDTO response = CuentaResponseDTO.fromDomain(cuenta);
        URI location = URI.create("/api/v1/cuentas/" + cuenta.getId());

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    public CuentaResponseDTO getById(@PathVariable Long id) {
        Cuenta cuenta = cuentaUseCase.getCuentaById(id);
        CuentaResponseDTO response = CuentaResponseDTO.fromDomain(cuenta);
        return response;
    }

    @GetMapping
    public List<CuentaResponseDTO> getByClienteId(@RequestParam Long clienteId) {
        List<Cuenta> cuentas = cuentaUseCase.getCuentasByClienteId(clienteId);
        List<CuentaResponseDTO> responses = new ArrayList<>();
        for (Cuenta cuenta : cuentas) {
            CuentaResponseDTO response = CuentaResponseDTO.fromDomain(cuenta);
            responses.add(response);
        }
        return responses;
    }

    @PutMapping("/{id}")
    public CuentaResponseDTO update(@PathVariable Long id,
            @Valid @RequestBody ActualizarCuentaRequestDTO request) {
        ActualizarCuentaCommand command = new ActualizarCuentaCommand(
                request.tipoCuenta(),
                request.estado());
        Cuenta cuenta = cuentaUseCase.updateCuenta(id, command);
        CuentaResponseDTO response = CuentaResponseDTO.fromDomain(cuenta);
        return response;
    }
}
