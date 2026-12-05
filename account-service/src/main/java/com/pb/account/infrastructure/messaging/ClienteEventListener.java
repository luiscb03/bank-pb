package com.pb.account.infrastructure.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pb.account.application.command.ProcesarClienteEventCommand;
import com.pb.account.application.usecase.ClienteEventUseCase;
import com.pb.account.infrastructure.config.RabbitConfiguration;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class ClienteEventListener {

    private final ObjectMapper objectMapper;
    private final ClienteEventUseCase clienteEventUseCase;

    @RabbitListener(queues = RabbitConfiguration.CLIENTE_EVENTS_QUEUE)
    public void receive(Message message) {

        ClienteEventMessage event;
        try {
            event = objectMapper.readValue(message.getBody(), ClienteEventMessage.class);
        } catch (IOException exception) {
            throw new AmqpRejectAndDontRequeueException("El evento de cliente no tiene un formato valido",
                    exception);
        }

        if (event.eventId() == null || event.clienteId() == null || event.nombre() == null
                || event.activo() == null || event.tipoEvento() == null || event.fechaEvento() == null) {
            throw new AmqpRejectAndDontRequeueException("El evento de cliente esta incompleto");
        }

        ProcesarClienteEventCommand command = new ProcesarClienteEventCommand(
                event.clienteId(),
                event.nombre(),
                event.activo(),
                event.tipoEvento());

        try {
            clienteEventUseCase.processClienteEvent(command);
        } catch (IllegalArgumentException exception) {
            throw new AmqpRejectAndDontRequeueException("El evento de cliente no es valido", exception);
        }
    }
}
