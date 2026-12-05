package com.pb.customer.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ClienteTest {

    @Test
    void newCustomerCanBeMarkedAsDeleted() {
        Cliente cliente = createCustomer();

        assertThat(cliente.isActivo()).isTrue();

        cliente.markAsDeleted();
        assertThat(cliente.isActivo()).isFalse();
    }

    private Cliente createCustomer() {
        return Cliente.builder()
                .nombre("Ana Perez")
                .genero("Female")
                .edad(30)
                .identificacion("ID-123")
                .direccion("Los lamentos")
                .telefono("0991234567")
                .contrasenaHash("encoded-password")
                .build();
    }
}
