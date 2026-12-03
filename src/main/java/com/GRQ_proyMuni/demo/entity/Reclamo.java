package com.GRQ_proyMuni.demo.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "reclamo")
public class Reclamo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reclamo")
    private Integer idReclamo;

    @Column(name = "codigo_seguimiento", length = 50)
    private String codigoSeguimiento;

    @Column(name = "numero_documento", length = 30)
    @Size(max = 30, message = "El número de documento no puede superar 30 caracteres.")
    private String numeroDocumento;

    @Column(name = "fecha_documento")
    @PastOrPresent(message = "La fecha del documento no puede ser futura.")
    private LocalDate fechaDocumento;

    @Column(name = "asunto", nullable = false, length = 200)
    @NotBlank(message = "El asunto es obligatorio.")
    @Size(max = 200, message = "El asunto no puede superar 200 caracteres.")
    private String asunto;

    @Column(name = "descripcion", nullable = false, columnDefinition = "TEXT")
    @NotBlank(message = "La descripción es obligatoria.")
    @Size(max = 5000, message = "La descripción no puede superar 5000 caracteres.")
    private String descripcion;

    @Column(name = "archivo_evidencia", length = 255)
    private String archivoEvidencia;

    @PositiveOrZero(message = "La cantidad de folios no puede ser negativa.")
    private Integer folios;

    @Column(name = "observaciones", columnDefinition = "TEXT")
    @Size(max = 500, message = "Las observaciones no pueden superar 500 caracteres.")
    private String observaciones;

    @Column(name = "prioridad", length = 30)
    @Pattern(regexp = "^(?:ALTA|MEDIA|BAJA)?$", message = "Selecciona una prioridad válida.")
    private String prioridad;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;

    @Column(name = "fecha_cierre")
    private LocalDateTime fechaCierre;

    @Column(name = "fecha_vencimiento")
    private LocalDateTime fechaVencimiento;

    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "id_tipo_documento", nullable = false)
    private TipoDocumento tipoDocumento;

    @ManyToOne
    @JoinColumn(name = "id_categoria", nullable = false)
    private Categoria categoria;

    @ManyToOne
    @JoinColumn(name = "id_estado", nullable = false)
    private Estado estado;

    @ManyToOne
    @JoinColumn(name = "id_area", nullable = false)
    private Area area;

    public Reclamo() {
    }

    public Integer getIdReclamo() { return idReclamo; }
    public void setIdReclamo(Integer idReclamo) { this.idReclamo = idReclamo; }
    public String getCodigoSeguimiento() { return codigoSeguimiento; }
    public void setCodigoSeguimiento(String codigoSeguimiento) { this.codigoSeguimiento = codigoSeguimiento; }
    public String getNumeroDocumento() { return numeroDocumento; }
    public void setNumeroDocumento(String numeroDocumento) { this.numeroDocumento = numeroDocumento; }
    public LocalDate getFechaDocumento() { return fechaDocumento; }
    public void setFechaDocumento(LocalDate fechaDocumento) { this.fechaDocumento = fechaDocumento; }
    public String getAsunto() { return asunto; }
    public void setAsunto(String asunto) { this.asunto = asunto; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getArchivoEvidencia() { return archivoEvidencia; }
    public void setArchivoEvidencia(String archivoEvidencia) { this.archivoEvidencia = archivoEvidencia; }
    public Integer getFolios() { return folios; }
    public void setFolios(Integer folios) { this.folios = folios; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
    public String getPrioridad() { return prioridad; }
    public void setPrioridad(String prioridad) { this.prioridad = prioridad; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }
    public LocalDateTime getFechaCierre() { return fechaCierre; }
    public void setFechaCierre(LocalDateTime fechaCierre) { this.fechaCierre = fechaCierre; }
    public LocalDateTime getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(LocalDateTime fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public TipoDocumento getTipoDocumento() { return tipoDocumento; }
    public void setTipoDocumento(TipoDocumento tipoDocumento) { this.tipoDocumento = tipoDocumento; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
    public Area getArea() { return area; }
    public void setArea(Area area) { this.area = area; }
}