package com.GRQ_proyMuni.demo.service;

import com.GRQ_proyMuni.demo.entity.Rol;
import com.GRQ_proyMuni.demo.entity.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CustomUserDetailsServiceTest {

    @Test
    void mapsExistingCiudadanoRoleToUsuarioAuthority() {
        UsuarioService usuarios = mock(UsuarioService.class);
        Usuario ciudadano = new Usuario();
        ciudadano.setCorreo("ciudadano@correo.test");
        ciudadano.setPassword("pbkdf2$...");
        ciudadano.setEstadoActivo(true);
        Rol rol = new Rol();
        rol.setNombreRol("Ciudadano");
        ciudadano.setRol(rol);
        when(usuarios.buscarPorCorreo("ciudadano@correo.test"))
                .thenReturn(Optional.of(ciudadano));

        UserDetails details = new CustomUserDetailsService(usuarios)
                .loadUserByUsername("ciudadano@correo.test");

        assertEquals("ROLE_USUARIO", details.getAuthorities().iterator().next().getAuthority());
        assertEquals("ciudadano@correo.test", details.getUsername());
    }

    @Test
    void disablesInactiveAccounts() {
        UsuarioService usuarios = mock(UsuarioService.class);
        Usuario account = new Usuario();
        account.setCorreo("inactivo@correo.test");
        account.setPassword("pbkdf2$...");
        account.setEstadoActivo(false);
        Rol rol = new Rol();
        rol.setNombreRol("Revisor");
        account.setRol(rol);
        when(usuarios.buscarPorCorreo("inactivo@correo.test"))
                .thenReturn(Optional.of(account));

        UserDetails details = new CustomUserDetailsService(usuarios)
                .loadUserByUsername("inactivo@correo.test");

        assertFalse(details.isEnabled());
    }
}
