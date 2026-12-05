package com.pb.customer.infrastructure.messaging;

import com.pb.customer.application.event.ClienteEvent;
import com.pb.customer.application.port.out.ClienteEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
@RequiredArgsConstructor
public class RabbitClienteEventPublisher implements ClienteEventPublisher {

    private static final String EXCHANGE = "clientes.events";

    private final RabbitTemplate rabbitTemplate;

    @Override
    public void publish(ClienteEvent event) {
        rabbitTemplate.convertAndSend(
                EXCHANGE, "cliente." + event.tipoEvento().toLowerCase(Locale.ROOT), event);
    }
}
