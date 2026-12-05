package com.pb.customer.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "clientes", uniqueConstraints = {
        @UniqueConstraint(name = "uk_clientes_identificacion", columnNames = "identificacion")
})
public class ClienteEntity extends PersonaEntity {

    @Column(name = "contrasena_hash", length = 255, nullable = false)
    private String contrasenaHash;

    @Column(name = "activo", nullable = false)
    private boolean activo;

    public ClienteEntity(Long id, String nombre, String genero, int edad, String identificacion,
            String direccion, String telefono, String contrasenaHash, boolean activo) {
        super(id, nombre, genero, edad, identificacion, direccion, telefono);
        this.contrasenaHash = contrasenaHash;
        this.activo = activo;
    }
}