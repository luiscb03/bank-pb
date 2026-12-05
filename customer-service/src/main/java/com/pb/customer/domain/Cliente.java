package com.pb.customer.domain;

import lombok.Builder;
import lombok.Getter;

@Getter
public final class Cliente extends Persona {

    private String contrasenaHash;
    private boolean activo;

    @Builder
    public Cliente(String nombre, String genero, int edad, String identificacion,
            String direccion, String telefono, String contrasenaHash) {
        this(null, nombre, genero, edad, identificacion, direccion, telefono, contrasenaHash, true);
    }

    public Cliente(Long id, String nombre, String genero, int edad, String identificacion,
            String direccion, String telefono, String contrasenaHash, boolean activo) {
        super(id, nombre, genero, edad, identificacion, direccion, telefono);
        this.contrasenaHash = contrasenaHash;
        this.activo = activo;
    }

    public void updatePersonalData(String nombre, String genero, int edad, String identificacion,
            String direccion, String telefono) {
        super.updatePersonalData(nombre, genero, edad, identificacion, direccion, telefono);
    }

    public void updatePasswordHash(String contrasenaHash) {
        this.contrasenaHash = contrasenaHash;
    }

    public void markAsDeleted() {
        this.activo = false;
    }
}
