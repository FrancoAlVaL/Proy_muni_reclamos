package com.GRQ_proyMuni.demo.security;

import com.GRQ_proyMuni.demo.service.CustomUserDetailsService;
import com.GRQ_proyMuni.demo.service.PasswordService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.security.web.FilterChainProxy;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class SecurityApiIntegrationTest {

    private static final String EMAIL = "jwt-test@correo.com";
    private static final String PASSWORD = "contrasena-segura";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private FilterChainProxy springSecurityFilterChain;

    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private PasswordService passwordService;

    @Value("${app.jwt.secret}")
    private String secret;

    @MockitoBean
    private CustomUserDetailsService userDetailsService;

    private UserDetails usuario;

    @BeforeEach
    void prepararUsuario() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(springSecurityFilterChain)
                .build();
        usuario = User.withUsername(EMAIL)
                .password(passwordService.hash(PASSWORD))
                .authorities("ROLE_USUARIO")
                .build();
        when(userDetailsService.loadUserByUsername(EMAIL)).thenReturn(usuario);
    }

    @Test
    void loginCorrectoDevuelveTokenYRoles() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"correo":"jwt-test@correo.com","password":"contrasena-segura"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.correo").value(EMAIL))
                .andExpect(jsonPath("$.roles[0]").value("ROLE_USUARIO"));
    }

    @Test
    void loginIncorrectoDevuelve401() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"correo":"jwt-test@correo.com","password":"incorrecta"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void ausenciaDeTokenDevuelve401() throws Exception {
        mockMvc.perform(get("/api/v1/catalogos/areas"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenInvalidoDevuelve401() throws Exception {
        mockMvc.perform(get("/api/v1/catalogos/areas")
                        .header("Authorization", "Bearer invalido"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenVencidoDevuelve401() throws Exception {
        String token = Jwts.builder()
                .subject(EMAIL)
                .issuedAt(Date.from(Instant.now().minusSeconds(60)))
                .expiration(Date.from(Instant.now().minusSeconds(1)))
                .signWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)))
                .compact();

        mockMvc.perform(get("/api/v1/catalogos/areas")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rolSinPermisoDevuelve403() throws Exception {
        mockMvc.perform(post("/api/v1/catalogos/areas")
                        .header("Authorization", "Bearer " + jwtService.generateToken(usuario))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombreArea":"Área de prueba","descripcion":"Prueba","estadoActivo":true}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void rolAutenticadoPuedeConsultarCatalogos() throws Exception {
        mockMvc.perform(get("/api/v1/catalogos/areas")
                        .header("Authorization", "Bearer " + jwtService.generateToken(usuario)))
                .andExpect(status().isOk());
    }

    @Test
    void formularioWebSigueDisponible() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk());
    }
}
