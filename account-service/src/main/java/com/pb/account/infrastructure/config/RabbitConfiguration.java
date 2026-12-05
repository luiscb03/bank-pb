package com.pb.account.infrastructure.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Qualifier;

@Configuration
public class RabbitConfiguration {

    public static final String CLIENTE_EVENTS_QUEUE = "account.clientes.events";

    private static final String CLIENTE_EVENTS_EXCHANGE = "clientes.events";
    private static final String DEAD_LETTER_EXCHANGE = "account.events.dlx";
    private static final String DEAD_LETTER_QUEUE = "account.clientes.events.dlq";
    private static final String DEAD_LETTER_ROUTING_KEY = "account.clientes.events";

    @Bean
    public TopicExchange clientesEventsExchange() {
        return new TopicExchange(CLIENTE_EVENTS_EXCHANGE, true, false);
    }

    @Bean
    public Queue accountClienteEventsQueue() {
        return QueueBuilder.durable(CLIENTE_EVENTS_QUEUE)
                .withArgument("x-dead-letter-exchange", DEAD_LETTER_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", DEAD_LETTER_ROUTING_KEY)
                .build();
    }

    @Bean
    public Binding accountClienteEventsBinding(
            @Qualifier("accountClienteEventsQueue") Queue accountClienteEventsQueue,
            TopicExchange clientesEventsExchange) {
        return BindingBuilder.bind(accountClienteEventsQueue)
                .to(clientesEventsExchange)
                .with("cliente.*");
    }

    @Bean
    public DirectExchange accountDeadLetterExchange() {
        return new DirectExchange(DEAD_LETTER_EXCHANGE, true, false);
    }

    @Bean
    public Queue accountClienteEventsDeadLetterQueue() {
        return QueueBuilder.durable(DEAD_LETTER_QUEUE).build();
    }

    @Bean
    public Binding accountClienteEventsDeadLetterBinding(
            @Qualifier("accountClienteEventsDeadLetterQueue") Queue accountClienteEventsDeadLetterQueue,
            DirectExchange accountDeadLetterExchange) {

        return BindingBuilder.bind(accountClienteEventsDeadLetterQueue)
                .to(accountDeadLetterExchange)
                .with(DEAD_LETTER_ROUTING_KEY);
    }
}
