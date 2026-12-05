package com.pb.account.domain;

import lombok.Getter;

import java.math.BigDecimal;

@Getter
public final class Cuenta {

    private final Long id;
    private final String numeroCuenta;
    private final Long clienteId;
    private final BigDecimal saldoInicial;
    private BigDecimal saldoDisponible;
    private String tipoCuenta;
    private boolean estado;

    public Cuenta(Long id, String numeroCuenta, String tipoCuenta, BigDecimal saldoInicial,
            BigDecimal saldoDisponible, boolean estado, Long clienteId) {
        this.id = id;
        this.numeroCuenta = numeroCuenta;
        this.tipoCuenta = tipoCuenta;
        this.saldoInicial = saldoInicial;
        this.saldoDisponible = saldoDisponible;
        this.estado = estado;
        this.clienteId = clienteId;
    }

    public void update(String tipoCuenta, boolean estado) {
        this.tipoCuenta = tipoCuenta;
        this.estado = estado;
    }

    public void updateSaldoDisponible(BigDecimal saldoDisponible) {
        this.saldoDisponible = saldoDisponible;
    }

    public void markAsInactive() {
        if (estado) {
            this.estado = false;
        }
    }
}
