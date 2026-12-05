package com.pb.account.presentation.controller;

import com.pb.account.application.command.ActualizarMovimientoCommand;
import com.pb.account.application.command.RegistrarMovimientoCommand;
import com.pb.account.application.usecase.MovimientoUseCase;
import com.pb.account.domain.Movimiento;
import com.pb.account.presentation.dto.ActualizarMovimientoRequestDTO;
import com.pb.account.presentation.dto.MovimientoResponseDTO;
import com.pb.account.presentation.dto.RegistrarMovimientoRequestDTO;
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
@RequestMapping("/api/v1/movimientos")
public class MovimientoController {

    private final MovimientoUseCase movimientoUseCase;

    @PostMapping
    public ResponseEntity<MovimientoResponseDTO> create(
            @Valid @RequestBody RegistrarMovimientoRequestDTO request) {
        RegistrarMovimientoCommand command = new RegistrarMovimientoCommand(
                request.cuentaId(),
                request.valor());
        Movimiento movimiento = movimientoUseCase.createMovimiento(command);
        MovimientoResponseDTO response = MovimientoResponseDTO.fromDomain(movimiento);
        URI location = URI.create("/api/v1/movimientos/" + movimiento.getId());

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    public MovimientoResponseDTO getById(@PathVariable Long id) {
        Movimiento movimiento = movimientoUseCase.getMovimientoById(id);
        MovimientoResponseDTO response = MovimientoResponseDTO.fromDomain(movimiento);
        return response;
    }

    @GetMapping
    public List<MovimientoResponseDTO> getByCuentaId(@RequestParam Long cuentaId) {
        List<Movimiento> movimientos = movimientoUseCase.getMovimientosByCuentaId(cuentaId);
        List<MovimientoResponseDTO> responses = new ArrayList<>();
        for (Movimiento movimiento : movimientos) {
            MovimientoResponseDTO response = MovimientoResponseDTO.fromDomain(movimiento);
            responses.add(response);
        }
        return responses;
    }

    @PutMapping("/{id}")
    public MovimientoResponseDTO update(@PathVariable Long id,
            @Valid @RequestBody ActualizarMovimientoRequestDTO request) {
        ActualizarMovimientoCommand command = new ActualizarMovimientoCommand(request.valor());
        Movimiento movimiento = movimientoUseCase.updateMovimiento(id, command);
        MovimientoResponseDTO response = MovimientoResponseDTO.fromDomain(movimiento);
        return response;
    }
}
