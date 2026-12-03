package com.GRQ_proyMuni.demo.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "tipo_documento")
public class TipoDocumento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tipo_documento")
    private Integer idTipoDocumento;

    @Column(name = "nombre_tipo", nullable = false, length = 100)
    @NotBlank(message = "El nombre del tipo de documento es obligatorio.")
    @Size(min = 2, max = 100,
            message = "El nombre del tipo de documento debe tener entre 2 y 100 caracteres.")
    @Pattern(regexp = "^[\\p{L}][\\p{L}\\p{N}]*(?: [\\p{L}\\p{N}]+)*$",
            message = "El nombre del tipo de documento debe iniciar con una letra y no puede contener símbolos.")
    private String nombreTipo;

    @Column(name = "descripcion", length = 255)
    @Size(max = 255, message = "La descripción no puede superar 255 caracteres.")
    private String descripcion;

    public TipoDocumento() {
    }

    public Integer getIdTipoDocumento() {
        return idTipoDocumento;
    }

    public void setIdTipoDocumento(Integer idTipoDocumento) {
        this.idTipoDocumento = idTipoDocumento;
    }

    public String getNombreTipo() {
        return nombreTipo;
    }

    public void setNombreTipo(String nombreTipo) {
        this.nombreTipo = nombreTipo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}

