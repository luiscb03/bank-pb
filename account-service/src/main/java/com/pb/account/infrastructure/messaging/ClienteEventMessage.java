package com.pb.account.infrastructure.messaging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ClienteEventMessage(
        UUID eventId,
        Long clienteId,
        String nombre,
        Boolean activo,
        String tipoEvento,
        Instant fechaEvento) {
}
