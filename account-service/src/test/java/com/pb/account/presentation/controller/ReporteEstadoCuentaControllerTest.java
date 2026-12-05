package com.pb.account.presentation.controller;

import com.pb.account.application.command.ReporteEstadoCuentaCommand;
import com.pb.account.application.result.CuentaEstadoDTO;
import com.pb.account.application.result.MovimientoEstadoDTO;
import com.pb.account.application.result.ReporteEstadoCuentaDTO;
import com.pb.account.application.usecase.ReporteEstadoCuentaUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReporteEstadoCuentaController.class)
class ReporteEstadoCuentaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReporteEstadoCuentaUseCase reporteEstadoCuentaUseCase;

    @Test
    void getEstadoCuentaReturnsTheRequestedReport() throws Exception {
        LocalDate fechaInicio = LocalDate.of(2026, 1, 1);
        LocalDate fechaFin = LocalDate.of(2026, 1, 31);
        when(reporteEstadoCuentaUseCase.generar(any(ReporteEstadoCuentaCommand.class)))
                .thenReturn(createReporte(fechaInicio, fechaFin));

        mockMvc.perform(get("/api/v1/reportes")
                        .param("clienteId", "3")
                        .param("fechaInicio", "2026-01-01")
                        .param("fechaFin", "2026-01-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clienteId").value(3))
                .andExpect(jsonPath("$.cliente").value("Ana Perez"))
                .andExpect(jsonPath("$.cuentas[0].numeroCuenta").value("478758"))
                .andExpect(jsonPath("$.movimientos[0].tipoMovimiento").value("DEPOSITO"));

        verify(reporteEstadoCuentaUseCase).generar(
                new ReporteEstadoCuentaCommand(3L, fechaInicio, fechaFin));
    }

    private ReporteEstadoCuentaDTO createReporte(LocalDate fechaInicio, LocalDate fechaFin) {
        CuentaEstadoDTO cuenta = new CuentaEstadoDTO(
                10L, "478758", "Ahorros", new BigDecimal("100.00"),
                new BigDecimal("150.00"), true);
        MovimientoEstadoDTO movimiento = new MovimientoEstadoDTO(
                LocalDateTime.of(2026, 1, 5, 10, 0), "Ana Perez", "478758", "Ahorros",
                new BigDecimal("100.00"), true, "DEPOSITO",
                new BigDecimal("50.00"), new BigDecimal("150.00"));
        return new ReporteEstadoCuentaDTO(
                3L, "Ana Perez", fechaInicio, fechaFin, List.of(cuenta), List.of(movimiento));
    }
}
