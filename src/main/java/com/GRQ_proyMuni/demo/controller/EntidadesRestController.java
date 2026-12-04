package com.GRQ_proyMuni.demo.controller;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.GRQ_proyMuni.demo.entity.Reclamo;
import com.GRQ_proyMuni.demo.entity.Respuesta;
import com.GRQ_proyMuni.demo.entity.Usuario;
import com.GRQ_proyMuni.demo.repository.AreaRepository;
import com.GRQ_proyMuni.demo.repository.CategoriaRepository;
import com.GRQ_proyMuni.demo.repository.EstadoRepository;
import com.GRQ_proyMuni.demo.repository.ReclamoRepository;
import com.GRQ_proyMuni.demo.repository.RespuestaRepository;
import com.GRQ_proyMuni.demo.repository.RolRepository;
import com.GRQ_proyMuni.demo.repository.TipoDocumentoRepository;
import com.GRQ_proyMuni.demo.repository.UsuarioRepository;
import com.GRQ_proyMuni.demo.service.PasswordService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/** API REST CRUD para las tablas principales del sistema de reclamos. */
@RestController
@RequestMapping("/api/v1")
public class EntidadesRestController {

    private final ReclamoRepository reclamos;
    private final UsuarioRepository usuarios;
    private final RespuestaRepository respuestas;
    private final TipoDocumentoRepository tiposDocumento;
    private final CategoriaRepository categorias;
    private final EstadoRepository estados;
    private final AreaRepository areas;
    private final RolRepository roles;
    private final PasswordService passwordService;

    public EntidadesRestController(ReclamoRepository reclamos,
                                    UsuarioRepository usuarios,
                                    RespuestaRepository respuestas,
                                    TipoDocumentoRepository tiposDocumento,
                                    CategoriaRepository categorias,
                                    EstadoRepository estados,
                                    AreaRepository areas,
                                    RolRepository roles,
                                    PasswordService passwordService) {
        this.reclamos = reclamos;
        this.usuarios = usuarios;
        this.respuestas = respuestas;
        this.tiposDocumento = tiposDocumento;
        this.categorias = categorias;
        this.estados = estados;
        this.areas = areas;
        this.roles = roles;
        this.passwordService = passwordService;
    }

    // ============================ RECLAMOS ============================

    @GetMapping("/reclamos")
    @PreAuthorize("isAuthenticated()")
    public List<ReclamoDTO> listarReclamos() {
        Usuario actor = usuarioAutenticado();
        return reclamos.findAll().stream()
                .filter(reclamo -> puedeConsultar(reclamo, actor))
                .map(this::aDTO).toList();
    }

    @GetMapping("/reclamos/{id}")
    @PreAuthorize("isAuthenticated()")
    public ReclamoDTO obtenerReclamo(@PathVariable Integer id) {
        Reclamo reclamo = buscarReclamo(id);
        exigirAcceso(reclamo);
        return aDTO(reclamo);
    }

    @PostMapping("/reclamos")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'OPERADOR', 'USUARIO')")
    @Transactional
    public ResponseEntity<ReclamoDTO> crearReclamo(@Valid @RequestBody ReclamoRequest req) {
        Usuario actor = usuarioAutenticado();
        if (tieneRol("OPERADOR") && !actor.getArea().getIdArea().equals(req.areaId())) {
            throw prohibido();
        }
        Reclamo r = new Reclamo();
        aplicar(r, req, true);
        if (r.getFechaRegistro() == null) r.setFechaRegistro(LocalDateTime.now());
        if (r.getCodigoSeguimiento() == null || r.getCodigoSeguimiento().isBlank()) {
            r.setCodigoSeguimiento("REC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        Reclamo guardado = reclamos.save(r);
        return ResponseEntity.created(URI.create("/api/v1/reclamos/" + guardado.getIdReclamo()))
                .body(aDTO(guardado));
    }

    @PutMapping("/reclamos/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'OPERADOR', 'USUARIO')")
    @Transactional
    public ReclamoDTO actualizarReclamo(@PathVariable Integer id,
                                        @Valid @RequestBody ReclamoRequest req) {
        Reclamo r = buscarReclamo(id);
        exigirAcceso(r);
        aplicar(r, req, false);
        return aDTO(reclamos.save(r));
    }

    @DeleteMapping("/reclamos/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Transactional
    public ResponseEntity<Void> eliminarReclamo(@PathVariable Integer id) {
        Reclamo r = buscarReclamo(id);
        try {
            reclamos.delete(r);
            reclamos.flush();
            return ResponseEntity.noContent().build();
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar el reclamo porque tiene respuestas o historial asociado.");
        }
    }

    private void aplicar(Reclamo r, ReclamoRequest req, boolean nuevo) {
        boolean esCiudadano = tieneRol("USUARIO");
        boolean ciudadanoActualizando = !nuevo && esCiudadano;
        if (!ciudadanoActualizando) {
            if (!(nuevo && esCiudadano)) {
                r.setCodigoSeguimiento(req.codigoSeguimiento());
            }
            if (!esCiudadano && req.fechaRegistro() != null) {
                r.setFechaRegistro(req.fechaRegistro());
            }
            if (!esCiudadano) {
                r.setFechaCierre(req.fechaCierre());
                r.setFechaVencimiento(req.fechaVencimiento());
            }
        }
        r.setNumeroDocumento(req.numeroDocumento());
        r.setFechaDocumento(req.fechaDocumento());
        r.setAsunto(req.asunto());
        r.setDescripcion(req.descripcion());
        r.setArchivoEvidencia(req.archivoEvidencia());
        r.setFolios(req.folios());
        r.setObservaciones(req.observaciones());
        r.setPrioridad(req.prioridad());
        if (tieneRol("ADMINISTRADOR") || (nuevo && !tieneRol("USUARIO"))) {
            r.setUsuario(usuarios.findById(req.usuarioId()).orElseThrow(() -> noExiste("Usuario")));
        } else if (nuevo) {
            r.setUsuario(usuarioAutenticado());
        }
        r.setTipoDocumento(tiposDocumento.findById(req.tipoDocumentoId())
                .orElseThrow(() -> noExiste("Tipo de documento")));
        r.setCategoria(categorias.findById(req.categoriaId()).orElseThrow(() -> noExiste("Categoría")));
        if (!ciudadanoActualizando) {
            if (nuevo && esCiudadano) {
                r.setEstado(estados.findAll().stream()
                        .filter(estado -> "Pendiente".equalsIgnoreCase(estado.getNombreEstado()))
                        .findFirst()
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                                "El estado Pendiente no está configurado.")));
            } else {
                r.setEstado(estados.findById(req.estadoId()).orElseThrow(() -> noExiste("Estado")));
            }
        }
        if (nuevo && esCiudadano) {
            r.setArea(usuarioAutenticado().getArea());
        } else if (tieneRol("ADMINISTRADOR") || nuevo) {
            r.setArea(areas.findById(req.areaId())
                    .orElseThrow(() -> noExiste("Área")));
        }
    }

    private Reclamo buscarReclamo(Integer id) {
        return reclamos.findById(id).orElseThrow(() -> noExiste("Reclamo"));
    }

    private ReclamoDTO aDTO(Reclamo r) {
        return new ReclamoDTO(r.getIdReclamo(), r.getCodigoSeguimiento(), r.getNumeroDocumento(),
                r.getFechaDocumento(), r.getAsunto(), r.getDescripcion(), r.getArchivoEvidencia(),
                r.getFolios(), r.getObservaciones(), r.getPrioridad(), r.getFechaRegistro(),
                r.getFechaCierre(), r.getFechaVencimiento(), r.getUsuario().getIdUsuario(),
                r.getTipoDocumento().getIdTipoDocumento(), r.getCategoria().getIdCategoria(),
                r.getEstado().getIdEstado(), r.getArea().getIdArea());
    }

    // ============================ USUARIOS ============================

    @GetMapping("/usuarios")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public List<UsuarioDTO> listarUsuarios() {
        return usuarios.findAll().stream().map(this::usuarioDTO).toList();
    }

    @GetMapping("/usuarios/{id}")
    @PreAuthorize("isAuthenticated()")
    public UsuarioDTO obtenerUsuario(@PathVariable Integer id) {
        Usuario usuario = buscarUsuario(id);
        if (!tieneRol("ADMINISTRADOR")
                && !usuario.getIdUsuario().equals(usuarioAutenticado().getIdUsuario())) {
            throw prohibido();
        }
        return usuarioDTO(usuario);
    }

    @PostMapping("/usuarios")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Transactional
    public ResponseEntity<UsuarioDTO> crearUsuario(@Valid @RequestBody UsuarioRequest req) {
        if (usuarios.findByCorreoIgnoreCase(req.correo().trim()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado.");
        }
        if (usuarios.findByNumeroDocumentoIgnoreCase(req.numeroDocumento().trim()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El documento ya está registrado.");
        }
        Usuario u = new Usuario();
        aplicar(u, req, true);
        Usuario guardado = usuarios.save(u);
        return ResponseEntity.created(URI.create("/api/v1/usuarios/" + guardado.getIdUsuario()))
                .body(usuarioDTO(guardado));
    }

    @PutMapping("/usuarios/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Transactional
    public UsuarioDTO actualizarUsuario(@PathVariable Integer id,
                                        @Valid @RequestBody UsuarioRequest req) {
        Usuario u = buscarUsuario(id);
        usuarios.findByCorreoIgnoreCase(req.correo().trim()).ifPresent(otro -> {
            if (!otro.getIdUsuario().equals(id))
                throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado.");
        });
        usuarios.findByNumeroDocumentoIgnoreCase(req.numeroDocumento().trim()).ifPresent(otro -> {
            if (!otro.getIdUsuario().equals(id))
                throw new ResponseStatusException(HttpStatus.CONFLICT, "El documento ya está registrado.");
        });
        aplicar(u, req, false);
        return usuarioDTO(usuarios.save(u));
    }

    @DeleteMapping("/usuarios/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Transactional
    public ResponseEntity<Void> eliminarUsuario(@PathVariable Integer id) {
        Usuario u = buscarUsuario(id);
        try {
            usuarios.delete(u);
            usuarios.flush();
            return ResponseEntity.noContent().build();
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar el usuario porque tiene reclamos o respuestas asociados.");
        }
    }

    private void aplicar(Usuario u, UsuarioRequest req, boolean nuevo) {
        u.setTipoDocumento(req.tipoDocumento());
        u.setNumeroDocumento(req.numeroDocumento());
        u.setNombre(req.nombre());
        u.setApellidos(req.apellidos());
        u.setFechaNacimiento(req.fechaNacimiento());
        u.setGenero(req.genero());
        u.setCorreo(req.correo());
        u.setCelular(req.celular());
        u.setDireccion(req.direccion());
        if (req.password() != null && !req.password().isBlank()) {
            u.setPassword(passwordService.hash(req.password()));
        } else if (nuevo) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña es obligatoria.");
        }
        if (nuevo || req.estadoActivo() != null) u.setEstadoActivo(req.estadoActivo() == null || req.estadoActivo());
        if (nuevo) u.setFechaRegistro(LocalDateTime.now());
        u.setRol(roles.findById(req.rolId()).orElseThrow(() -> noExiste("Rol")));
        u.setArea(areas.findById(req.areaId()).orElseThrow(() -> noExiste("Área")));
    }

    private Usuario buscarUsuario(Integer id) {
        return usuarios.findById(id).orElseThrow(() -> noExiste("Usuario"));
    }

    // Nunca se devuelve password en la respuesta JSON.
    private UsuarioDTO usuarioDTO(Usuario u) {
        return new UsuarioDTO(u.getIdUsuario(), u.getTipoDocumento(), u.getNumeroDocumento(),
                u.getNombre(), u.getApellidos(), u.getFechaNacimiento(), u.getGenero(), u.getCorreo(),
                u.getCelular(), u.getDireccion(), u.getFechaRegistro(), u.getUltimoAcceso(),
                u.getEstadoActivo(), u.getRol().getIdRol(), u.getArea().getIdArea());
    }

    // ============================ RESPUESTAS ============================

    @GetMapping("/respuestas")
    @PreAuthorize("isAuthenticated()")
    public List<RespuestaDTO> listarRespuestas() {
        Usuario actor = usuarioAutenticado();
        return respuestas.findAll().stream()
                .filter(respuesta -> puedeConsultar(respuesta.getReclamo(), actor))
                .map(this::respuestaDTO).toList();
    }

    @GetMapping("/respuestas/{id}")
    @PreAuthorize("isAuthenticated()")
    public RespuestaDTO obtenerRespuesta(@PathVariable Integer id) {
        Respuesta respuesta = buscarRespuesta(id);
        exigirAcceso(respuesta.getReclamo());
        return respuestaDTO(respuesta);
    }

    @PostMapping("/respuestas")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'OPERADOR')")
    @Transactional
    public ResponseEntity<RespuestaDTO> crearRespuesta(@Valid @RequestBody RespuestaRequest req) {
        Respuesta r = new Respuesta();
        aplicar(r, req);
        exigirAcceso(r.getReclamo());
        r.setUsuario(usuarioAutenticado());
        if (r.getFechaRespuesta() == null) r.setFechaRespuesta(LocalDateTime.now());
        Respuesta guardada = respuestas.save(r);
        return ResponseEntity.created(URI.create("/api/v1/respuestas/" + guardada.getIdRespuesta()))
                .body(respuestaDTO(guardada));
    }

    @PutMapping("/respuestas/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'OPERADOR')")
    @Transactional
    public RespuestaDTO actualizarRespuesta(@PathVariable Integer id,
                                            @Valid @RequestBody RespuestaRequest req) {
        Respuesta r = buscarRespuesta(id);
        exigirAcceso(r.getReclamo());
        aplicar(r, req);
        exigirAcceso(r.getReclamo());
        return respuestaDTO(respuestas.save(r));
    }

    @DeleteMapping("/respuestas/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Transactional
    public ResponseEntity<Void> eliminarRespuesta(@PathVariable Integer id) {
        respuestas.delete(buscarRespuesta(id));
        return ResponseEntity.noContent().build();
    }

    private void aplicar(Respuesta r, RespuestaRequest req) {
        r.setContenido(req.contenido());
        r.setFechaRespuesta(req.fechaRespuesta() == null ? LocalDateTime.now() : req.fechaRespuesta());
        r.setEstadoRespuesta(req.estadoRespuesta());
        r.setArchivoAdjunto(req.archivoAdjunto());
        r.setReclamo(reclamos.findById(req.reclamoId()).orElseThrow(() -> noExiste("Reclamo")));
    }

    private Usuario usuarioAutenticado() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return usuarios.findByCorreoIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    private boolean tieneRol(String rol) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_" + rol));
    }

    private boolean puedeConsultar(Reclamo reclamo, Usuario actor) {
        if (tieneRol("ADMINISTRADOR")) {
            return true;
        }
        if (tieneRol("USUARIO")) {
            return reclamo.getUsuario().getIdUsuario().equals(actor.getIdUsuario());
        }
        return (tieneRol("OPERADOR") || tieneRol("REVISOR"))
                && reclamo.getArea().getIdArea().equals(actor.getArea().getIdArea());
    }

    private void exigirAcceso(Reclamo reclamo) {
        if (!puedeConsultar(reclamo, usuarioAutenticado())) {
            throw prohibido();
        }
    }

    private ResponseStatusException prohibido() {
        return new ResponseStatusException(HttpStatus.FORBIDDEN, "No tiene permisos para este recurso.");
    }

    private Respuesta buscarRespuesta(Integer id) {
        return respuestas.findById(id).orElseThrow(() -> noExiste("Respuesta"));
    }

    private RespuestaDTO respuestaDTO(Respuesta r) {
        return new RespuestaDTO(r.getIdRespuesta(), r.getContenido(), r.getFechaRespuesta(),
                r.getEstadoRespuesta(), r.getArchivoAdjunto(), r.getReclamo().getIdReclamo(),
                r.getUsuario().getIdUsuario());
    }

    private ResponseStatusException noExiste(String entidad) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, entidad + " no encontrado.");
    }

    // ============================ DTOs DE ENTRADA/SALIDA ============================

    public record ReclamoRequest(
            String codigoSeguimiento,
            @Size(max = 30) String numeroDocumento,
            java.time.LocalDate fechaDocumento,
            @NotBlank @Size(max = 200) String asunto,
            @NotBlank @Size(max = 5000) String descripcion,
            String archivoEvidencia,
            @PositiveOrZero Integer folios,
            @Size(max = 500) String observaciones,
            @Pattern(regexp = "^(ALTA|MEDIA|BAJA)?$") String prioridad,
            LocalDateTime fechaRegistro,
            LocalDateTime fechaCierre,
            LocalDateTime fechaVencimiento,
            @NotNull @Positive Integer usuarioId,
            @NotNull @Positive Integer tipoDocumentoId,
            @NotNull @Positive Integer categoriaId,
            @NotNull @Positive Integer estadoId,
            @NotNull @Positive Integer areaId) {}

    public record ReclamoDTO(Integer idReclamo, String codigoSeguimiento, String numeroDocumento,
            java.time.LocalDate fechaDocumento, String asunto, String descripcion,
            String archivoEvidencia, Integer folios, String observaciones, String prioridad,
            LocalDateTime fechaRegistro, LocalDateTime fechaCierre, LocalDateTime fechaVencimiento,
            Integer usuarioId, Integer tipoDocumentoId, Integer categoriaId, Integer estadoId, Integer areaId) {}

    public record UsuarioRequest(
            @NotBlank @Size(max = 50) String tipoDocumento,
            @NotBlank @Size(max = 30) String numeroDocumento,
            @NotBlank @Size(min = 2, max = 100) String nombre,
            @NotBlank @Size(min = 2, max = 150) String apellidos,
            java.time.LocalDate fechaNacimiento,
            String genero,
            @NotBlank @Email @Size(max = 150) String correo,
            String celular,
            String direccion,
            @Size(min = 8, max = 128) String password,
            Boolean estadoActivo,
            @NotNull @Positive Integer rolId,
            @NotNull @Positive Integer areaId) {}

    public record UsuarioDTO(Integer idUsuario, String tipoDocumento, String numeroDocumento,
            String nombre, String apellidos, java.time.LocalDate fechaNacimiento, String genero,
            String correo, String celular, String direccion, LocalDateTime fechaRegistro,
            LocalDateTime ultimoAcceso, Boolean estadoActivo, Integer rolId, Integer areaId) {}

    public record RespuestaRequest(
            @NotBlank @Size(max = 5000) String contenido,
            LocalDateTime fechaRespuesta,
            @Size(max = 50) String estadoRespuesta,
            String archivoAdjunto,
            @NotNull @Positive Integer reclamoId,
            @NotNull @Positive Integer usuarioId) {}

    public record RespuestaDTO(Integer idRespuesta, String contenido, LocalDateTime fechaRespuesta,
            String estadoRespuesta, String archivoAdjunto, Integer reclamoId, Integer usuarioId) {}
}
