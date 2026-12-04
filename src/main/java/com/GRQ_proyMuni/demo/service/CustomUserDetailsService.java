package com.GRQ_proyMuni.demo.service;

import com.GRQ_proyMuni.demo.entity.Usuario;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UserDetailsPasswordService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.Locale;

@Service
public class CustomUserDetailsService implements UserDetailsService, UserDetailsPasswordService {

    private final UsuarioService usuarioService;

    public CustomUserDetailsService(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @Override
    public UserDetails loadUserByUsername(String correo)
            throws UsernameNotFoundException {

        Usuario usuario = usuarioService.buscarPorCorreo(correo)
                .orElseThrow(() ->
                        new UsernameNotFoundException("Usuario no encontrado"));

        String rol = normalizarRol(usuario.getRol().getNombreRol());

        return User.builder()
                .username(usuario.getCorreo())
                .password(usuario.getPassword())
                .authorities("ROLE_" + rol)
                .disabled(!Boolean.TRUE.equals(usuario.getEstadoActivo()))
                .build();
    }

    private String normalizarRol(String nombreRol) {
        String normalizado = Normalizer.normalize(nombreRol, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replaceAll("[^a-zA-Z0-9]", "")
                .toUpperCase(Locale.ROOT);
        return switch (normalizado) {
            case "CIUDADANO", "CIUDADANA" -> "USUARIO";
            default -> normalizado;
        };
    }

    @Override
    public UserDetails updatePassword(UserDetails user, String newPassword) {
        Usuario usuario = usuarioService.buscarPorCorreo(user.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
        usuario.setPassword(newPassword);
        usuarioService.guardar(usuario);
        return loadUserByUsername(usuario.getCorreo());
    }
}