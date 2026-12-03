package com.GRQ_proyMuni.demo.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "area")
public class Area {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_area")
    private Integer idArea;

    @Column(name = "nombre_area", nullable = false, length = 100)
    @NotBlank(message = "El nombre del área es obligatorio.")
    @Size(min = 2, max = 100, message = "El nombre del área debe tener entre 2 y 100 caracteres.")
    @Pattern(regexp = "^[\\p{L}][\\p{L}\\p{N}]*(?: [\\p{L}\\p{N}]+)*$",
            message = "El nombre del área debe iniciar con una letra y no puede contener símbolos.")
    private String nombreArea;

    @Column(name = "descripcion", length = 255)
    @Size(max = 255, message = "La descripción no puede superar 255 caracteres.")
    private String descripcion;

    @Column(name = "estado_activo", nullable = false)
    @NotNull(message = "Indica si el área está activa.")
    private Boolean estadoActivo = true;

    public Area() {
    }

    public Integer getIdArea() {
        return idArea;
    }

    public void setIdArea(Integer idArea) {
        this.idArea = idArea;
    }

    public String getNombreArea() {
        return nombreArea;
    }

    public void setNombreArea(String nombreArea) {
        this.nombreArea = nombreArea;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Boolean getEstadoActivo() {
        return estadoActivo;
    }

    public void setEstadoActivo(Boolean estadoActivo) {
        this.estadoActivo = estadoActivo;
    }
}