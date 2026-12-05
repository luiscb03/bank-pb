package com.pb.customer.application.event;

import java.time.Instant;
import java.util.UUID;

public record ClienteEvent(
        UUID eventId,
        Long clienteId,
        String nombre,
        boolean activo,
        String tipoEvento,
        Instant fechaEvento) {
}
