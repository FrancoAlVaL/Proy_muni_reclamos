package com.GRQ_proyMuni.demo.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

public class AtencionForm {

    @NotNull(message = "Selecciona un estado.")
    @Positive(message = "Selecciona un estado válido.")
    private Integer estado;

    @NotNull(message = "Selecciona un área.")
    @Positive(message = "Selecciona un área válida.")
    private Integer area;

    @NotBlank(message = "Selecciona una prioridad.")
    @Pattern(regexp = "^(?:ALTA|MEDIA|BAJA)$", message = "Selecciona una prioridad válida.")
    private String prioridad;

    @Size(max = 500, message = "Las observaciones no pueden superar 500 caracteres.")
    private String observacion;

    @NotBlank(message = "La respuesta al ciudadano es obligatoria.")
    @Size(max = 5000, message = "La respuesta no puede superar 5000 caracteres.")
    private String respuesta;

    private MultipartFile archivo;

    public Integer getEstado() { return estado; }
    public void setEstado(Integer estado) { this.estado = estado; }
    public Integer getArea() { return area; }
    public void setArea(Integer area) { this.area = area; }
    public String getPrioridad() { return prioridad; }
    public void setPrioridad(String prioridad) { this.prioridad = prioridad; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
    public String getRespuesta() { return respuesta; }
    public void setRespuesta(String respuesta) { this.respuesta = respuesta; }
    public MultipartFile getArchivo() { return archivo; }
    public void setArchivo(MultipartFile archivo) { this.archivo = archivo; }
}
