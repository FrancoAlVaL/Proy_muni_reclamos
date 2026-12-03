package com.GRQ_proyMuni.demo.web;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class UsuarioEdicionForm {

    @NotBlank(message = "Selecciona un tipo de documento.")
    @Size(max = 50, message = "El tipo de documento no puede superar 50 caracteres.")
    private String tipoDocumento;

    @NotBlank(message = "El número de documento es obligatorio.")
    @Size(max = 30, message = "El documento no puede superar 30 caracteres.")
    @Pattern(regexp = "^[\\p{L}\\p{N}-]+$", message = "El documento contiene caracteres no permitidos.")
    private String numeroDocumento;

    @NotBlank(message = "Los nombres son obligatorios.")
    @Size(min = 2, max = 100, message = "Los nombres deben tener entre 2 y 100 caracteres.")
    @Pattern(regexp = "^[\\p{L}]+(?:[ '\\u002D][\\p{L}]+)*$",
            message = "Los nombres solo pueden contener letras, espacios, guiones y apóstrofes.")
    private String nombre;

    @NotBlank(message = "Los apellidos son obligatorios.")
    @Size(min = 2, max = 150, message = "Los apellidos deben tener entre 2 y 150 caracteres.")
    @Pattern(regexp = "^[\\p{L}]+(?:[ '\\u002D][\\p{L}]+)*$",
            message = "Los apellidos solo pueden contener letras, espacios, guiones y apóstrofes.")
    private String apellidos;

    @NotBlank(message = "El correo es obligatorio.")
    @Email(message = "Ingresa un correo válido.")
    @Size(max = 150, message = "El correo no puede superar 150 caracteres.")
    @Pattern(regexp = "^\\S+$", message = "El correo no puede contener espacios.")
    private String correo;

    @Pattern(regexp = "^(?:9[0-9]{8})?$", message = "Ingresa un celular peruano válido de 9 dígitos.")
    private String celular;

    @NotNull(message = "Selecciona un rol.")
    @Positive(message = "Selecciona un rol válido.")
    private Integer rolId;

    @NotNull(message = "Selecciona un área.")
    @Positive(message = "Selecciona un área válida.")
    private Integer areaId;

    public String getTipoDocumento() { return tipoDocumento; }
    public void setTipoDocumento(String tipoDocumento) { this.tipoDocumento = tipoDocumento; }
    public String getNumeroDocumento() { return numeroDocumento; }
    public void setNumeroDocumento(String numeroDocumento) { this.numeroDocumento = numeroDocumento; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getCelular() { return celular; }
    public void setCelular(String celular) { this.celular = celular; }
    public Integer getRolId() { return rolId; }
    public void setRolId(Integer rolId) { this.rolId = rolId; }
    public Integer getAreaId() { return areaId; }
    public void setAreaId(Integer areaId) { this.areaId = areaId; }
}
