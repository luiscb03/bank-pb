package com.pb.customer.domain;

import lombok.Getter;

@Getter
public abstract class Persona {

    private final Long id;
    private String nombre;
    private String genero;
    private int edad;
    private String identificacion;
    private String direccion;
    private String telefono;

    protected Persona(Long id, String nombre, String genero, int edad,
            String identificacion, String direccion, String telefono) {
        this.id = id;
        updatePersonalData(nombre, genero, edad, identificacion, direccion, telefono);
    }

    protected void updatePersonalData(String nombre, String genero, int edad,
            String identificacion, String direccion, String telefono) {
        this.nombre = nombre;
        this.genero = genero;
        this.edad = edad;
        this.identificacion = identificacion;
        this.direccion = direccion;
        this.telefono = telefono;
    }
}