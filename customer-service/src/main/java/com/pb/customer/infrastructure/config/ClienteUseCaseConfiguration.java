package com.pb.customer.infrastructure.config;

import com.pb.customer.application.port.out.ClienteRepository;
import com.pb.customer.application.port.out.ClienteEventPublisher;
import com.pb.customer.application.port.out.PasswordHasher;
import com.pb.customer.application.usecase.ClienteUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClienteUseCaseConfiguration {

    @Bean
    public ClienteUseCase clienteUseCase(ClienteRepository clienteRepository, PasswordHasher passwordHasher,
            ClienteEventPublisher clienteEventPublisher) {
        return new ClienteUseCase(clienteRepository, passwordHasher, clienteEventPublisher);
    }
}
