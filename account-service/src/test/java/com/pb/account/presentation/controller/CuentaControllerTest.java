package com.pb.account.presentation.controller;

import com.pb.account.application.command.ActualizarCuentaCommand;
import com.pb.account.application.command.CrearCuentaCommand;
import com.pb.account.application.usecase.CuentaUseCase;
import com.pb.account.domain.Cuenta;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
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

@WebMvcTest(CuentaController.class)
class CuentaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CuentaUseCase cuentaUseCase;

    @Test
    void createCuentaReturnsCreatedResponse() throws Exception {
        when(cuentaUseCase.createCuenta(any(CrearCuentaCommand.class))).thenReturn(createCuenta());

        mockMvc.perform(post("/api/v1/cuentas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequestBody()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/cuentas/10"))
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.numeroCuenta").value("478758"))
                .andExpect(jsonPath("$.estado").value(true));

        verify(cuentaUseCase).createCuenta(new CrearCuentaCommand(
                3L, "478758", "Ahorros", new BigDecimal("100.00")));
    }

    @Test
    void getCuentaByIdReturnsTheCuenta() throws Exception {
        when(cuentaUseCase.getCuentaById(10L)).thenReturn(createCuenta());

        mockMvc.perform(get("/api/v1/cuentas/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.saldoDisponible").value(100.00));
    }

    @Test
    void getCuentasByClienteIdReturnsOnlyThatClientsCuentas() throws Exception {
        when(cuentaUseCase.getCuentasByClienteId(3L)).thenReturn(List.of(createCuenta()));

        mockMvc.perform(get("/api/v1/cuentas").param("clienteId", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].clienteId").value(3))
                .andExpect(jsonPath("$[0].numeroCuenta").value("478758"));

        verify(cuentaUseCase).getCuentasByClienteId(3L);
    }

    @Test
    void updateCuentaChangesItsState() throws Exception {
        Cuenta inactive = new Cuenta(10L, "478758", "Ahorros", new BigDecimal("100.00"),
                new BigDecimal("100.00"), false, 3L);
        when(cuentaUseCase.updateCuenta(eq(10L), any(ActualizarCuentaCommand.class))).thenReturn(inactive);

        mockMvc.perform(put("/api/v1/cuentas/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tipoCuenta": "Ahorros",
                                  "estado": false
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value(false));

        verify(cuentaUseCase).updateCuenta(10L,
                new ActualizarCuentaCommand("Ahorros", false));
    }

    @Test
    void createCuentaWithInvalidDataReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/cuentas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "clienteId": 3,
                                  "numeroCuenta": "478758",
                                  "tipoCuenta": "Ahorros",
                                  "saldoInicial": -1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Solicitud invalida"));
    }

    private String createRequestBody() {
        return """
                {
                  "clienteId": 3,
                  "numeroCuenta": "478758",
                  "tipoCuenta": "Ahorros",
                  "saldoInicial": 100.00
                }
                """;
    }

    private Cuenta createCuenta() {
        return new Cuenta(10L, "478758", "Ahorros", new BigDecimal("100.00"),
                new BigDecimal("100.00"), true, 3L);
    }
}
