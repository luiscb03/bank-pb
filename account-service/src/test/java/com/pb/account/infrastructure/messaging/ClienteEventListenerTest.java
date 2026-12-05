package com.pb.account.infrastructure.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pb.account.application.command.ProcesarClienteEventCommand;
import com.pb.account.application.usecase.ClienteEventUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ClienteEventListenerTest {

    @Mock
    private ClienteEventUseCase clienteEventUseCase;

    private ClienteEventListener clienteEventListener;

    @BeforeEach
    void setUp() {
        ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();
        clienteEventListener = new ClienteEventListener(objectMapper, clienteEventUseCase);
    }

    @Test
    void receiveClienteEventSendsItsDataToTheUseCase() {
        UUID eventId = UUID.fromString("e1598d4b-0031-4f61-8b25-7f71639bb3d3");
        Instant fechaEvento = Instant.parse("2026-01-01T10:00:00Z");
        String body = """
                {
                  "eventId": "%s",
                  "clienteId": 3,
                  "nombre": "Ana Perez",
                  "activo": true,
                  "tipoEvento": "CREADO",
                  "fechaEvento": "%s"
                }
                """.formatted(eventId, fechaEvento);

        clienteEventListener.receive(new Message(body.getBytes(StandardCharsets.UTF_8)));

        verify(clienteEventUseCase).processClienteEvent(
                new ProcesarClienteEventCommand(3L, "Ana Perez", true, "CREADO"));
    }

    @Test
    void receiveInvalidJsonRejectsTheMessageWithoutRequeuing() {
        Message message = new Message("not-json".getBytes(StandardCharsets.UTF_8));

        assertThrows(AmqpRejectAndDontRequeueException.class,
                () -> clienteEventListener.receive(message));
    }

    @Test
    void receiveIncompleteEventRejectsTheMessageWithoutRequeuing() {
        String body = """
                {
                  "clienteId": 3,
                  "nombre": "Ana Perez",
                  "activo": true,
                  "tipoEvento": "CREADO"
                }
                """;

        assertThrows(AmqpRejectAndDontRequeueException.class,
                () -> clienteEventListener.receive(new Message(body.getBytes(StandardCharsets.UTF_8))));
    }
}
