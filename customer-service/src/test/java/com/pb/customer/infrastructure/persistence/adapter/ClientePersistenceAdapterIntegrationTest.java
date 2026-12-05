package com.pb.customer.infrastructure.persistence.adapter;

import com.pb.customer.CustomerServiceApplication;
import com.pb.customer.application.port.out.ClienteRepository;
import com.pb.customer.application.port.out.ClienteEventPublisher;
import com.pb.customer.domain.Cliente;
import com.pb.customer.application.exception.ClienteYaExisteException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Testcontainers
@SpringBootTest(
        classes = CustomerServiceApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration")
class ClientePersistenceAdapterIntegrationTest {

    @Container
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine");

    @Autowired
    private ClienteRepository clienteRepository;

    @MockitoBean
    private ClienteEventPublisher clienteEventPublisher;

    @DynamicPropertySource
    static void configureDataSource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Test
    void saveGeneratesIdAndCustomerCanBeReadBack() {
        Cliente cliente = Cliente.builder()
                .nombre("Ana Perez")
                .genero("Female")
                .edad(30)
                .identificacion("ID-123")
                .direccion("Los lamentos")
                .telefono("0991234567")
                .contrasenaHash("encoded-password")
                .build();

        Cliente saved = clienteRepository.save(cliente);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.isActivo()).isTrue();

        Cliente loaded = clienteRepository.findById(saved.getId()).orElseThrow();
        assertThat(loaded.getNombre()).isEqualTo("Ana Perez");
        assertThat(loaded.getIdentificacion()).isEqualTo("ID-123");
        assertThat(loaded.isActivo()).isTrue();
    }

    @Test
    void saveWithIdentificationAlreadyInUseThrowsConflict() {
        Cliente cliente = Cliente.builder()
                .nombre("Ana Perez")
                .genero("Female")
                .edad(30)
                .identificacion("ID-DUPLICATE-123")
                .direccion("Los lamentos")
                .telefono("0991234567")
                .contrasenaHash("encoded-password")
                .build();

        clienteRepository.save(cliente);

        assertThrows(ClienteYaExisteException.class, () -> clienteRepository.save(cliente));
    }

    @Test
    void inactiveClienteIsHiddenFromNormalQueriesButKeepsItsIdentification() {
        Cliente inactive = new Cliente(
                null,
                "Ana Perez",
                "Female",
                30,
                "ID-INACTIVE-123",
                "Los lamentos",
                "0991234567",
                "encoded-password",
                false);
        Cliente saved = clienteRepository.save(inactive);

        assertThat(clienteRepository.findById(saved.getId())).isEmpty();
        assertThat(clienteRepository.findByIdIncludingInactive(saved.getId())).isPresent();
        assertThat(clienteRepository.findByIdentificacion("ID-INACTIVE-123")).isPresent();
        assertThat(clienteRepository.findAll())
                .noneMatch(cliente -> cliente.getId().equals(saved.getId()));
    }
}
