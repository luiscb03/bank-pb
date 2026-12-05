package com.pb.account.presentation.dto;

import com.pb.account.domain.Cuenta;

import java.math.BigDecimal;

public record CuentaResponseDTO(
        Long id,
        String numeroCuenta,
        String tipoCuenta,
        BigDecimal saldoInicial,
        BigDecimal saldoDisponible,
        boolean estado,
        Long clienteId) {

    public static CuentaResponseDTO fromDomain(Cuenta cuenta) {
        return new CuentaResponseDTO(
                cuenta.getId(),
                cuenta.getNumeroCuenta(),
                cuenta.getTipoCuenta(),
                cuenta.getSaldoInicial(),
                cuenta.getSaldoDisponible(),
                cuenta.isEstado(),
                cuenta.getClienteId());
    }
}
