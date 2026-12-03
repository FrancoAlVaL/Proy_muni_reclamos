package com.GRQ_proyMuni.demo.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "estado")
public class Estado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_estado")
    private Integer idEstado;

    @Column(name = "nombre_estado", nullable = false, length = 100)
    @NotBlank(message = "El nombre del estado es obligatorio.")
    @Size(min = 2, max = 100, message = "El nombre del estado debe tener entre 2 y 100 caracteres.")
    @Pattern(regexp = "^[\\p{L}][\\p{L}\\p{N}]*(?: [\\p{L}\\p{N}]+)*$",
            message = "El nombre del estado debe iniciar con una letra y no puede contener símbolos.")
    private String nombreEstado;

    @Column(name = "descripcion", length = 255)
    @Size(max = 255, message = "La descripción no puede superar 255 caracteres.")
    private String descripcion;

    @Column(name = "orden_secuencia")
    @Min(value = 1, message = "El orden debe ser mayor que cero.")
    private Integer ordenSecuencia;

    public Estado() {
    }

    public Integer getIdEstado() {
        return idEstado;
    }

    public void setIdEstado(Integer idEstado) {
        this.idEstado = idEstado;
    }

    public String getNombreEstado() {
        return nombreEstado;
    }

    public void setNombreEstado(String nombreEstado) {
        this.nombreEstado = nombreEstado;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Integer getOrdenSecuencia() {
        return ordenSecuencia;
    }

    public void setOrdenSecuencia(Integer ordenSecuencia) {
        this.ordenSecuencia = ordenSecuencia;
    }
}