package com.pb.account.infrastructure.config;

import com.pb.account.application.port.out.ClienteProjectionRepository;
import com.pb.account.application.port.out.CuentaRepository;
import com.pb.account.application.port.out.MovimientoRepository;
import com.pb.account.application.usecase.ClienteEventUseCase;
import com.pb.account.application.usecase.CuentaUseCase;
import com.pb.account.application.usecase.MovimientoUseCase;
import com.pb.account.application.usecase.ReporteEstadoCuentaUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfiguration {

    @Bean
    public CuentaUseCase cuentaUseCase(CuentaRepository cuentaRepository,
            ClienteProjectionRepository clienteProjectionRepository) {
        return new CuentaUseCase(cuentaRepository, clienteProjectionRepository);
    }

    @Bean
    public MovimientoUseCase movimientoUseCase(CuentaRepository cuentaRepository,
            MovimientoRepository movimientoRepository,
            ClienteProjectionRepository clienteProjectionRepository) {
        return new MovimientoUseCase(cuentaRepository, movimientoRepository, clienteProjectionRepository);
    }

    @Bean
    public ClienteEventUseCase clienteEventUseCase(ClienteProjectionRepository clienteProjectionRepository,
            CuentaRepository cuentaRepository) {
        return new ClienteEventUseCase(clienteProjectionRepository, cuentaRepository);
    }

    @Bean
    public ReporteEstadoCuentaUseCase reporteEstadoCuentaUseCase(
            ClienteProjectionRepository clienteProjectionRepository,
            CuentaRepository cuentaRepository,
            MovimientoRepository movimientoRepository) {
        return new ReporteEstadoCuentaUseCase(clienteProjectionRepository, cuentaRepository,
                movimientoRepository);
    }
}
