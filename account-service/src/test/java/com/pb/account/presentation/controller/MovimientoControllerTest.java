package com.pb.account.presentation.controller;

import com.pb.account.application.command.ActualizarMovimientoCommand;
import com.pb.account.application.command.RegistrarMovimientoCommand;
import com.pb.account.application.usecase.MovimientoUseCase;
import com.pb.account.domain.Movimiento;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MovimientoController.class)
class MovimientoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MovimientoUseCase movimientoUseCase;

    @Test
    void createMovimientoAcceptsNegativeValues() throws Exception {
        when(movimientoUseCase.createMovimiento(any(RegistrarMovimientoCommand.class)))
                .thenReturn(createMovimiento());

        mockMvc.perform(post("/api/v1/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "cuentaId": 10,
                                  "valor": -25.00
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/movimientos/20"))
                .andExpect(jsonPath("$.tipoMovimiento").value("RETIRO"))
                .andExpect(jsonPath("$.valor").value(-25.00));

        verify(movimientoUseCase).createMovimiento(
                new RegistrarMovimientoCommand(10L, new BigDecimal("-25.00")));
    }

    @Test
    void getMovimientosByCuentaIdReturnsTheFilteredMovimientos() throws Exception {
        when(movimientoUseCase.getMovimientosByCuentaId(10L)).thenReturn(List.of(createMovimiento()));

        mockMvc.perform(get("/api/v1/movimientos").param("cuentaId", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].cuentaId").value(10))
                .andExpect(jsonPath("$[0].valor").value(-25.00));

        verify(movimientoUseCase).getMovimientosByCuentaId(10L);
    }

    @Test
    void getMovimientoByIdReturnsTheRequestedMovimiento() throws Exception {
        when(movimientoUseCase.getMovimientoById(20L)).thenReturn(createMovimiento());

        mockMvc.perform(get("/api/v1/movimientos/20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(20))
                .andExpect(jsonPath("$.saldo").value(75.00));
    }

    @Test
    void updateMovimientoSendsTheNewValueToTheUseCase() throws Exception {
        Movimiento updated = new Movimiento(21L, 10L, LocalDateTime.of(2026, 1, 1, 10, 0),
                "DEPOSITO", new BigDecimal("50.00"), new BigDecimal("125.00"), 20L);
        when(movimientoUseCase.updateMovimiento(eq(20L), any(ActualizarMovimientoCommand.class)))
                .thenReturn(updated);

        mockMvc.perform(put("/api/v1/movimientos/20")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "valor": 50.00
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipoMovimiento").value("DEPOSITO"))
                .andExpect(jsonPath("$.saldo").value(125.00));

        verify(movimientoUseCase).updateMovimiento(20L,
                new ActualizarMovimientoCommand(new BigDecimal("50.00")));
    }

    private Movimiento createMovimiento() {
        return new Movimiento(20L, 10L, LocalDateTime.of(2026, 1, 1, 10, 0),
                "RETIRO", new BigDecimal("-25.00"), new BigDecimal("75.00"), null);
    }
}
