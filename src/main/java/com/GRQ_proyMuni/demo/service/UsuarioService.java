package com.GRQ_proyMuni.demo.service;

import com.GRQ_proyMuni.demo.entity.Usuario;
import com.GRQ_proyMuni.demo.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    public Optional<Usuario> buscarPorId(Integer id) {
        return usuarioRepository.findById(id);
    }

    public Optional<Usuario> buscarPorCorreo(String correo) {
        return correo == null ? Optional.empty()
                : usuarioRepository.findByCorreoIgnoreCase(correo.trim());
    }

    public Optional<Usuario> buscarPorDni(String dni) {
        return dni == null ? Optional.empty()
                : usuarioRepository.findByNumeroDocumentoIgnoreCase(dni.trim());
    }

    public Usuario guardar(Usuario usuario) {
        if (usuario.getCorreo() != null) {
            usuario.setCorreo(usuario.getCorreo().trim().toLowerCase(Locale.ROOT));
        }
        if (usuario.getNumeroDocumento() != null) {
            usuario.setNumeroDocumento(usuario.getNumeroDocumento().trim().toUpperCase(Locale.ROOT));
        }
        return usuarioRepository.save(usuario);
    }

    public void eliminar(Integer id) {
        usuarioRepository.deleteById(id);
    }
}