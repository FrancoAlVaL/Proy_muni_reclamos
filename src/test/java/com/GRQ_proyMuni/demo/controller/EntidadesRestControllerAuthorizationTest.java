package com.GRQ_proyMuni.demo.controller;

import com.GRQ_proyMuni.demo.entity.Area;
import com.GRQ_proyMuni.demo.entity.Categoria;
import com.GRQ_proyMuni.demo.entity.Estado;
import com.GRQ_proyMuni.demo.entity.Reclamo;
import com.GRQ_proyMuni.demo.entity.TipoDocumento;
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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

class EntidadesRestControllerAuthorizationTest {

    private static final String EMAIL = "ciudadano@correo.test";
    private final ReclamoRepository reclamos = mock(ReclamoRepository.class);
    private final UsuarioRepository usuarios = mock(UsuarioRepository.class);
    private final TipoDocumentoRepository tiposDocumento = mock(TipoDocumentoRepository.class);
    private final CategoriaRepository categorias = mock(CategoriaRepository.class);
    private final EstadoRepository estados = mock(EstadoRepository.class);
    private final AreaRepository areas = mock(AreaRepository.class);

    private EntidadesRestController controller;
    private Usuario actor;

    @BeforeEach
    void setUp() {
        controller = new EntidadesRestController(
                reclamos, usuarios, mock(RespuestaRepository.class), tiposDocumento,
                categorias, estados, areas, mock(RolRepository.class), mock(PasswordService.class));
        actor = usuario(1, area(1));
        when(usuarios.findByCorreoIgnoreCase(EMAIL)).thenReturn(Optional.of(actor));
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void citizenCannotReadAnotherUsersClaim() {
        autenticar("USUARIO");
        Reclamo foreignClaim = reclamo(10, usuario(2, area(1)), area(1));
        when(reclamos.findById(10)).thenReturn(Optional.of(foreignClaim));

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class, () -> controller.obtenerReclamo(10));

        assertEquals(403, error.getStatusCode().value());
    }

    @Test
    void operatorCannotReadClaimOutsideAssignedArea() {
        autenticar("OPERADOR");
        Reclamo otherAreaClaim = reclamo(10, usuario(2, area(2)), area(2));
        when(reclamos.findById(10)).thenReturn(Optional.of(otherAreaClaim));

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class, () -> controller.obtenerReclamo(10));

        assertEquals(403, error.getStatusCode().value());
    }

    @Test
    void citizenUpdateCannotChangeOwnerTrackingOrWorkflowFields() {
        autenticar("USUARIO");
        LocalDateTime registered = LocalDateTime.of(2026, 1, 1, 10, 0);
        LocalDateTime closed = LocalDateTime.of(2026, 1, 2, 10, 0);
        Reclamo claim = reclamo(10, actor, area(1));
        claim.setCodigoSeguimiento("REC-ORIGINAL");
        claim.setFechaRegistro(registered);
        claim.setFechaCierre(closed);
        claim.setFechaVencimiento(closed.plusDays(2));
        claim.setTipoDocumento(tipoDocumento(1));
        claim.setCategoria(categoria(1));
        claim.setEstado(estado(1));
        when(reclamos.findById(10)).thenReturn(Optional.of(claim));
        when(tiposDocumento.findById(1)).thenReturn(Optional.of(tipoDocumento(1)));
        when(categorias.findById(1)).thenReturn(Optional.of(categoria(1)));
        when(reclamos.save(claim)).thenReturn(claim);

        controller.actualizarReclamo(10, new EntidadesRestController.ReclamoRequest(
                "REC-MANIPULADO", "123", LocalDate.of(2026, 1, 1),
                "Asunto editado", "Descripción editada", null, 0, null, "BAJA",
                registered.plusDays(1), null, null, 2, 1, 1, 2, 99));

        assertEquals("REC-ORIGINAL", claim.getCodigoSeguimiento());
        assertEquals(registered, claim.getFechaRegistro());
        assertEquals(closed, claim.getFechaCierre());
        assertEquals(1, claim.getEstado().getIdEstado());
        assertEquals(1, claim.getArea().getIdArea());
        assertEquals(1, claim.getUsuario().getIdUsuario());
        assertEquals("Asunto editado", claim.getAsunto());
    }

    @Test
    void citizenCreationUsesAuthenticatedOwnerAndPendingStatus() {
        autenticar("USUARIO");
        Area destinationArea = area(2);
        Estado pending = estado(1);
        pending.setNombreEstado("Pendiente");
        when(tiposDocumento.findById(1)).thenReturn(Optional.of(tipoDocumento(1)));
        when(categorias.findById(1)).thenReturn(Optional.of(categoria(1)));
        when(estados.findAll()).thenReturn(java.util.List.of(pending, estado(2)));
        when(areas.findById(2)).thenReturn(Optional.of(destinationArea));
        when(reclamos.save(org.mockito.ArgumentMatchers.any(Reclamo.class)))
                .thenAnswer(invocation -> {
                    Reclamo saved = invocation.getArgument(0);
                    saved.setIdReclamo(20);
                    return saved;
                });

        EntidadesRestController.ReclamoDTO result = controller.crearReclamo(
                new EntidadesRestController.ReclamoRequest(
                        "REC-ELEGIDO", "123", LocalDate.of(2026, 1, 1),
                        "Asunto", "Descripción", null, 0, null, "MEDIA",
                        LocalDateTime.of(2020, 1, 1, 0, 0),
                        LocalDateTime.now(), LocalDateTime.now().plusDays(2),
                        2, 1, 1, 2, 2)).getBody();

        assertEquals(1, result.usuarioId());
        assertEquals(1, result.estadoId());
        assertEquals(1, result.areaId());
        assertEquals("REC-", result.codigoSeguimiento().substring(0, 4));
        verify(reclamos).save(org.mockito.ArgumentMatchers.any(Reclamo.class));
    }

    private void autenticar(String role) {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(
                        EMAIL, null, AuthorityUtils.createAuthorityList("ROLE_" + role)));
    }

    private static Usuario usuario(int id, Area area) {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(id);
        usuario.setCorreo(id == 1 ? EMAIL : "otro@correo.test");
        usuario.setArea(area);
        return usuario;
    }

    private static Reclamo reclamo(int id, Usuario owner, Area area) {
        Reclamo reclamo = new Reclamo();
        reclamo.setIdReclamo(id);
        reclamo.setUsuario(owner);
        reclamo.setArea(area);
        return reclamo;
    }

    private static Area area(int id) {
        Area area = new Area();
        area.setIdArea(id);
        return area;
    }

    private static TipoDocumento tipoDocumento(int id) {
        TipoDocumento tipo = new TipoDocumento();
        tipo.setIdTipoDocumento(id);
        return tipo;
    }

    private static Categoria categoria(int id) {
        Categoria categoria = new Categoria();
        categoria.setIdCategoria(id);
        return categoria;
    }

    private static Estado estado(int id) {
        Estado estado = new Estado();
        estado.setIdEstado(id);
        return estado;
    }
}
