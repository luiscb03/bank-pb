package com.pb.customer.presentation.controller;

import com.pb.customer.application.command.CrearClienteCommand;
import com.pb.customer.application.command.ActualizarClienteCommand;
import com.pb.customer.application.exception.ClienteNoExisteException;
import com.pb.customer.application.exception.ClienteYaExisteException;
import com.pb.customer.application.usecase.ClienteUseCase;
import com.pb.customer.domain.Cliente;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ClienteController.class)
class ClienteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClienteUseCase clienteUseCase;

    @Test
    void createClienteReturnsCreatedResponseWithoutPasswordHash() throws Exception {
        when(clienteUseCase.createCliente(any(CrearClienteCommand.class))).thenReturn(createCliente());

        mockMvc.perform(post("/api/v1/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequestBody()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/clientes/15"))
                .andExpect(jsonPath("$.id").value(15))
                .andExpect(jsonPath("$.nombre").value("Ana Perez"))
                .andExpect(jsonPath("$.activo").value(true))
                .andExpect(jsonPath("$.contrasenaHash").doesNotExist());

        verify(clienteUseCase).createCliente(createCommand());
    }

    @Test
    void createClienteWithExistingIdentificationReturnsConflict() throws Exception {
        when(clienteUseCase.createCliente(any(CrearClienteCommand.class)))
                .thenThrow(new ClienteYaExisteException());

        mockMvc.perform(post("/api/v1/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequestBody()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Cliente duplicado"))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value("Ya existe un cliente con esa identificacion"))
                .andExpect(jsonPath("$.instance").value("/api/v1/clientes"));
    }

    @Test
    void getAllClientesReturnsTheClients() throws Exception {
        when(clienteUseCase.getAllClientes()).thenReturn(java.util.List.of(createCliente()));

        mockMvc.perform(get("/api/v1/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(15))
                .andExpect(jsonPath("$[0].nombre").value("Ana Perez"))
                .andExpect(jsonPath("$[0].activo").value(true));
    }

    @Test
    void getClienteByIdReturnsTheRequestedCliente() throws Exception {
        when(clienteUseCase.getClienteById(15L)).thenReturn(createCliente());

        mockMvc.perform(get("/api/v1/clientes/15"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(15))
                .andExpect(jsonPath("$.nombre").value("Ana Perez"));
    }

    @Test
    void getClienteByIdWhenItDoesNotExistReturnsNotFound() throws Exception {
        when(clienteUseCase.getClienteById(99L)).thenThrow(new ClienteNoExisteException(99L));

        mockMvc.perform(get("/api/v1/clientes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Cliente no encontrado"));
    }

    @Test
    void updateClienteReturnsUpdatedData() throws Exception {
        when(clienteUseCase.updateCliente(org.mockito.ArgumentMatchers.eq(15L),
                any(ActualizarClienteCommand.class))).thenReturn(createUpdatedCliente());

        mockMvc.perform(put("/api/v1/clientes/15")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateRequestBody()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(15))
                .andExpect(jsonPath("$.nombre").value("Ana Perez Updated"))
                .andExpect(jsonPath("$.contrasenaHash").doesNotExist());
    }

    @Test
    void deleteClienteReturnsNoContent() throws Exception {
        when(clienteUseCase.deleteCliente(15L)).thenReturn(createDeletedCliente());

        mockMvc.perform(delete("/api/v1/clientes/15"))
                .andExpect(status().isNoContent());

        verify(clienteUseCase).deleteCliente(15L);
    }

    @Test
    void createClienteWithInvalidDataReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Ana Perez",
                                  "genero": "Female",
                                  "edad": -1,
                                  "identificacion": "ID-123",
                                  "direccion": "Los lamentos",
                                  "telefono": "0991234567",
                                  "contrasena": "sample-password"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Solicitud invalida"));
    }

    private String createRequestBody() {
        return """
                {
                  "nombre": "Ana Perez",
                  "genero": "Female",
                  "edad": 30,
                  "identificacion": "ID-123",
                  "direccion": "Los lamentos",
                  "telefono": "0991234567",
                  "contrasena": "sample-password"
                }
                """;
    }

    private String updateRequestBody() {
        return """
                {
                  "nombre": "Ana Perez Updated",
                  "genero": "Female",
                  "edad": 31,
                  "identificacion": "ID-123",
                  "direccion": "New address",
                  "telefono": "0991234567",
                  "contrasena": "new-password"
                }
                """;
    }

    private CrearClienteCommand createCommand() {
        return new CrearClienteCommand(
                "Ana Perez",
                "Female",
                30,
                "ID-123",
                "Los lamentos",
                "0991234567",
                "sample-password");
    }

    private Cliente createCliente() {
        return new Cliente(
                15L,
                "Ana Perez",
                "Female",
                30,
                "ID-123",
                "Los lamentos",
                "0991234567",
                "encoded-password",
                true);
    }

    private Cliente createUpdatedCliente() {
        return new Cliente(
                15L,
                "Ana Perez Updated",
                "Female",
                31,
                "ID-123",
                "New address",
                "0991234567",
                "encoded-password",
                true);
    }

    private Cliente createDeletedCliente() {
        return new Cliente(
                15L,
                "Ana Perez",
                "Female",
                30,
                "ID-123",
                "Los lamentos",
                "0991234567",
                "encoded-password",
                false);
    }
}
