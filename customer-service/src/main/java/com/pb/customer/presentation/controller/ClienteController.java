package com.pb.customer.presentation.controller;

import com.pb.customer.application.command.ActualizarClienteCommand;
import com.pb.customer.application.command.ActualizarClienteParcialCommand;
import com.pb.customer.application.command.CrearClienteCommand;
import com.pb.customer.application.usecase.ClienteUseCase;
import com.pb.customer.domain.Cliente;
import com.pb.customer.presentation.dto.ActualizarClienteRequestDTO;
import com.pb.customer.presentation.dto.ActualizarClienteParcialRequestDTO;
import com.pb.customer.presentation.dto.ClienteResponseDTO;
import com.pb.customer.presentation.dto.CrearClienteRequestDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/clientes")
public class ClienteController {

    private final ClienteUseCase clienteUseCase;

    @PostMapping
    public ResponseEntity<ClienteResponseDTO> create(
            @Valid @RequestBody CrearClienteRequestDTO request) {
        CrearClienteCommand command = new CrearClienteCommand(
                request.nombre(),
                request.genero(),
                request.edad(),
                request.identificacion(),
                request.direccion(),
                request.telefono(),
                request.contrasena());

        Cliente cliente = clienteUseCase.createCliente(command);

        ClienteResponseDTO response = ClienteResponseDTO.fromDomain(cliente);
        URI location = URI.create("/api/v1/clientes/" + cliente.getId());

        return ResponseEntity
                .created(location)
                .body(response);
    }

    @GetMapping
    public List<ClienteResponseDTO> getAll() {
        List<Cliente> clientes = clienteUseCase.getAllClientes();
        List<ClienteResponseDTO> responses = new ArrayList<>();
        for (Cliente cliente : clientes) {
            ClienteResponseDTO response = ClienteResponseDTO.fromDomain(cliente);
            responses.add(response);
        }
        return responses;
    }

    @GetMapping("/{id}")
    public ClienteResponseDTO getById(@PathVariable Long id) {
        Cliente cliente = clienteUseCase.getClienteById(id);
        ClienteResponseDTO response = ClienteResponseDTO.fromDomain(cliente);
        return response;
    }

    @PutMapping("/{id}")
    public ClienteResponseDTO update(@PathVariable Long id,
            @Valid @RequestBody ActualizarClienteRequestDTO request) {
        ActualizarClienteCommand command = new ActualizarClienteCommand(
                request.nombre(),
                request.genero(),
                request.edad(),
                request.identificacion(),
                request.direccion(),
                request.telefono(),
                request.contrasena());

        Cliente cliente = clienteUseCase.updateCliente(id, command);
        ClienteResponseDTO response = ClienteResponseDTO.fromDomain(cliente);
        return response;
    }

    @PatchMapping("/{id}")
    public ClienteResponseDTO patch(@PathVariable Long id,
            @Valid @RequestBody ActualizarClienteParcialRequestDTO request) {
        ActualizarClienteParcialCommand command = new ActualizarClienteParcialCommand(
                request.nombre(),
                request.genero(),
                request.edad(),
                request.identificacion(),
                request.direccion(),
                request.telefono(),
                request.contrasena());

        Cliente cliente = clienteUseCase.patchCliente(id, command);
        ClienteResponseDTO response = ClienteResponseDTO.fromDomain(cliente);
        return response;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        clienteUseCase.deleteCliente(id);
        return ResponseEntity.noContent().build();
    }
}
