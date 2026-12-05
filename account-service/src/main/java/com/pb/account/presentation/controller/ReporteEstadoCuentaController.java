package com.pb.account.presentation.controller;

import com.pb.account.application.command.ReporteEstadoCuentaCommand;
import com.pb.account.application.result.ReporteEstadoCuentaDTO;
import com.pb.account.application.usecase.ReporteEstadoCuentaUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/reportes")
public class ReporteEstadoCuentaController {

    private final ReporteEstadoCuentaUseCase reporteEstadoCuentaUseCase;

    @GetMapping
    public ReporteEstadoCuentaDTO getEstadoCuenta(
            @RequestParam Long clienteId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        ReporteEstadoCuentaCommand command = new ReporteEstadoCuentaCommand(
                clienteId,
                fechaInicio,
                fechaFin);
        ReporteEstadoCuentaDTO reporte = reporteEstadoCuentaUseCase.generar(command);
        return reporte;
    }
}
