package com.GRQ_proyMuni.demo.controller;

import com.GRQ_proyMuni.demo.entity.Usuario;
import com.GRQ_proyMuni.demo.service.UsuarioService;
import com.GRQ_proyMuni.demo.service.RolService;
import com.GRQ_proyMuni.demo.service.AreaService;
import com.GRQ_proyMuni.demo.service.PasswordService;
import com.GRQ_proyMuni.demo.web.UsuarioEdicionForm;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private RolService rolService;

    @Autowired
    private AreaService areaService;

    @Autowired
    private PasswordService passwordService;

    // Mostrar formulario de registro 
    @GetMapping("/registro")
    public String mostrarRegistro(Model model) {
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("roles", rolService.listarTodos());
        return "registro";
    }

    // Procesar el registro de un nuevo usuario
    @PostMapping("/registro")
    public String guardarUsuario(@Valid @ModelAttribute Usuario usuario,
                                 BindingResult bindingResult,
    @RequestParam(required = false) String passwordConfirm,
                                 @RequestParam(required = false) String terms,
                                 HttpSession session,
                                 Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("error", "Revisa los datos ingresados y corrige los campos inválidos.");
            model.addAttribute("usuario", usuario);
            return "registro";
        }
        if (usuario.getCelular() == null || usuario.getCelular().isBlank()
                || usuario.getDireccion() == null || usuario.getDireccion().isBlank()) {
            model.addAttribute("error", "El teléfono y la dirección son obligatorios.");
            model.addAttribute("usuario", usuario);
            return "registro";
        }
        if (usuario.getGenero() == null || usuario.getGenero().isBlank()
                || !java.util.List.of("DNI", "CE").contains(usuario.getTipoDocumento())) {
            model.addAttribute("error", "Selecciona un tipo de documento y un género válidos.");
            model.addAttribute("usuario", usuario);
            return "registro";
        }
        if (usuario.getFechaNacimiento() == null) {
            model.addAttribute("error", "La fecha de nacimiento es obligatoria.");
            model.addAttribute("usuario", usuario);
            return "registro";
        }
        if ("DNI".equals(usuario.getTipoDocumento())
                && !usuario.getNumeroDocumento().matches("[0-9]{8}")) {
            model.addAttribute("error", "El DNI debe contener exactamente 8 dígitos.");
            model.addAttribute("usuario", usuario);
            return "registro";
        }
        if (!"on".equals(terms)) {
            model.addAttribute("error", "Debes aceptar los términos y condiciones.");
            return "registro";
        }
        if (usuario.getPassword() == null || usuario.getPassword().length() < 8
                || usuario.getPassword().length() > 128
                || !usuario.getPassword().equals(passwordConfirm)) {
            model.addAttribute("error", "La contraseña debe tener al menos 8 caracteres y coincidir con la confirmación.");
            return "registro";
        }
        var usuarioPorDni = usuarioService.buscarPorDni(usuario.getNumeroDocumento());
        var usuarioPorCorreo = usuarioService.buscarPorCorreo(usuario.getCorreo());
        Object sesionUsuario = session.getAttribute("authenticatedUserId");
        if (usuarioPorDni.isPresent()
                && (!(sesionUsuario instanceof Integer usuarioId)
                    || !usuarioPorDni.get().getIdUsuario().equals(usuarioId))) {
            model.addAttribute("error", "Ese documento ya tiene una cuenta. Inicia sesión para modificarla.");
            model.addAttribute("usuario", usuario);
            return "registro";
        }
        if (usuarioPorDni.isEmpty() && sesionUsuario instanceof Integer) {
            model.addAttribute("error", "Cierra sesión antes de registrar otra cuenta.");
            model.addAttribute("usuario", usuario);
            return "registro";
        }
        if (usuarioPorCorreo.isPresent() && (usuarioPorDni.isEmpty()
                || !usuarioPorCorreo.get().getIdUsuario().equals(usuarioPorDni.get().getIdUsuario()))) {
            model.addAttribute("error", "Ese correo ya está registrado. Inicia sesión o utiliza otro correo.");
            model.addAttribute("usuario", usuario);
            return "registro";
        }
        if (usuarioPorDni.isPresent()
                && !usuarioPorDni.get().getCorreo().equalsIgnoreCase(usuario.getCorreo())) {
            model.addAttribute("error", "El correo debe coincidir con el registrado para ese documento.");
            model.addAttribute("usuario", usuario);
            return "registro";
        }
        String passwordHash = passwordService.hash(usuario.getPassword());
        if (usuarioPorDni.isPresent()) {
            Usuario registrado = usuarioPorDni.get();
            registrado.setTipoDocumento(usuario.getTipoDocumento());
            registrado.setNumeroDocumento(usuario.getNumeroDocumento());
            registrado.setNombre(usuario.getNombre());
            registrado.setApellidos(usuario.getApellidos());
            registrado.setFechaNacimiento(usuario.getFechaNacimiento());
            registrado.setGenero(usuario.getGenero());
            registrado.setCorreo(usuario.getCorreo());
            registrado.setCelular(usuario.getCelular());
            registrado.setDireccion(usuario.getDireccion());
            usuario = registrado;
        } else {
            usuario.setIdUsuario(null);
            usuario.setUltimoAcceso(null);
            usuario.setRol(rolService.listarTodos().stream()
                    .filter(rol -> "Ciudadano".equalsIgnoreCase(rol.getNombreRol()))
                    .findFirst().orElseThrow(() -> new IllegalStateException("No existe el rol Ciudadano.")));
            usuario.setArea(areaService.listarTodos().stream()
                    .filter(area -> "Ciudadanía".equalsIgnoreCase(area.getNombreArea()))
                    .findFirst().orElseThrow(() -> new IllegalStateException("No existe el área Ciudadanía.")));
        }
        usuario.setPassword(passwordHash);
        usuario.setFechaRegistro(LocalDateTime.now());
        usuario.setEstadoActivo(true);
        usuarioService.guardar(usuario);
        return "redirect:/login";
    }

    // Lista de usuarios para el administrador
    @GetMapping("/lista")
    public String listarUsuarios(Model model, HttpSession session) {
        // Obtener usuario logueado
        Integer usuarioId = (Integer) session.getAttribute("authenticatedUserId");
        if (usuarioId != null) {
            var usuario = usuarioService.buscarPorId(usuarioId).orElse(null);
            model.addAttribute("usuario", usuario);
        }
        
        var usuarios = usuarioService.listarTodos();
        model.addAttribute("usuarios", usuarios);
        model.addAttribute("roles", rolService.listarTodos());
        model.addAttribute("areas", areaService.listarTodos());
        model.addAttribute("totalUsuarios", usuarios.size());
        model.addAttribute("activos", usuarios.stream().filter(u -> Boolean.TRUE.equals(u.getEstadoActivo())).count());
        model.addAttribute("inactivos", usuarios.stream().filter(u -> !Boolean.TRUE.equals(u.getEstadoActivo())).count());
        model.addAttribute("online", 0);
        return "usuarios";
    }

    @GetMapping("/{id}/editar")
    public String mostrarEdicionUsuario(@PathVariable Integer id, Model model) {
        Usuario usuario = usuarioService.buscarPorId(id)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND));
        model.addAttribute("usuario", usuario);
        model.addAttribute("form", crearFormularioEdicion(usuario));
        model.addAttribute("roles", rolService.listarTodos());
        model.addAttribute("areas", areaService.listarTodos());
        return "editar-usuario";
    }

    @PostMapping("/{id}/editar")
    public String actualizarUsuario(@PathVariable Integer id,
                                    @Valid @ModelAttribute("form") UsuarioEdicionForm form,
                                    BindingResult bindingResult,
                                    Model model,
                                    RedirectAttributes redirectAttributes) {
        Usuario usuario = usuarioService.buscarPorId(id)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND));

        if (bindingResult.hasErrors()) {
            return mostrarFormularioEdicion(model, usuario, form,
                    "Revisa los datos ingresados y corrige los campos inválidos.");
        }
        if ("DNI".equalsIgnoreCase(form.getTipoDocumento())
                && !form.getNumeroDocumento().matches("[0-9]{8}")) {
            return mostrarFormularioEdicion(model, usuario, form, "El DNI debe contener exactamente 8 dígitos.");
        }

        boolean correoDuplicado = usuarioService.buscarPorCorreo(form.getCorreo())
                .filter(otro -> !otro.getIdUsuario().equals(id)).isPresent();
        boolean documentoDuplicado = usuarioService.buscarPorDni(form.getNumeroDocumento())
                .filter(otro -> !otro.getIdUsuario().equals(id)).isPresent();
        if (correoDuplicado || documentoDuplicado) {
            return mostrarFormularioEdicion(model, usuario, form, "El correo o documento ya está registrado.");
        }

        var rol = rolService.buscarPorId(form.getRolId());
        var area = areaService.buscarPorId(form.getAreaId());
        if (rol.isEmpty() || area.isEmpty()) {
            return mostrarFormularioEdicion(model, usuario, form, "Selecciona un rol y un área válidos.");
        }

        usuario.setTipoDocumento(form.getTipoDocumento());
        usuario.setNumeroDocumento(form.getNumeroDocumento());
        usuario.setNombre(form.getNombre());
        usuario.setApellidos(form.getApellidos());
        usuario.setCorreo(form.getCorreo());
        usuario.setCelular(form.getCelular() == null || form.getCelular().isBlank() ? null : form.getCelular());
        usuario.setRol(rol.get());
        usuario.setArea(area.get());
        usuarioService.guardar(usuario);
        redirectAttributes.addFlashAttribute("mensaje", "Usuario actualizado correctamente.");
        return "redirect:/usuarios/lista";
    }

    @PostMapping
    public String crearUsuarioAdministrativo(@Valid @ModelAttribute Usuario usuario,
                                             BindingResult bindingResult,
    @RequestParam(required = false) String passwordConfirm,
                                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error",
                    "Revisa los datos ingresados y corrige los campos inválidos.");
            return "redirect:/usuarios/lista";
        }
        if (usuario.getCelular() == null || usuario.getCelular().isBlank()) {
            redirectAttributes.addFlashAttribute("error", "El teléfono es obligatorio.");
            return "redirect:/usuarios/lista";
        }
        if (!java.util.List.of("DNI", "CE").contains(usuario.getTipoDocumento())
                || ("DNI".equals(usuario.getTipoDocumento())
                    && !usuario.getNumeroDocumento().matches("[0-9]{8}"))) {
            redirectAttributes.addFlashAttribute("error", "Ingresa un tipo y número de documento válidos.");
            return "redirect:/usuarios/lista";
        }
        if (usuario.getPassword() == null || usuario.getPassword().length() < 8
                || usuario.getPassword().length() > 128
                || !usuario.getPassword().equals(passwordConfirm)) {
            redirectAttributes.addFlashAttribute("error",
                    "La contraseña debe tener entre 8 y 128 caracteres y coincidir con la confirmación.");
            return "redirect:/usuarios/lista";
        }
        if (usuarioService.buscarPorCorreo(usuario.getCorreo()).isPresent()
                || usuarioService.buscarPorDni(usuario.getNumeroDocumento()).isPresent()) {
            redirectAttributes.addFlashAttribute("error", "El correo o documento ya está registrado.");
            return "redirect:/usuarios/lista";
        }
        usuario.setIdUsuario(null);
        usuario.setUltimoAcceso(null);
        usuario.setFechaRegistro(LocalDateTime.now());
        usuario.setEstadoActivo(true);
        usuario.setPassword(passwordService.hash(usuario.getPassword()));
        if (usuario.getRol() == null || usuario.getRol().getIdRol() == null
                || usuario.getArea() == null || usuario.getArea().getIdArea() == null) {
            redirectAttributes.addFlashAttribute("error", "Selecciona un rol y un área válidos.");
            return "redirect:/usuarios/lista";
        }
        usuario.setRol(rolService.listarTodos().stream()
                .filter(rol -> rol.getIdRol().equals(usuario.getRol().getIdRol()))
                .findFirst().orElse(null));
        usuario.setArea(areaService.listarTodos().stream()
                .filter(area -> area.getIdArea().equals(usuario.getArea().getIdArea()))
                .findFirst().orElse(null));
        if (usuario.getRol() == null || usuario.getArea() == null) {
            redirectAttributes.addFlashAttribute("error", "Selecciona un rol y un área existentes.");
            return "redirect:/usuarios/lista";
        }
        usuarioService.guardar(usuario);
        return "redirect:/usuarios/lista";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstadoUsuario(@PathVariable Integer id) {
        Usuario usuario = usuarioService.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el usuario."));
        usuario.setEstadoActivo(!Boolean.TRUE.equals(usuario.getEstadoActivo()));
        usuarioService.guardar(usuario);
        return "redirect:/usuarios/lista";
    }

    private UsuarioEdicionForm crearFormularioEdicion(Usuario usuario) {
        UsuarioEdicionForm form = new UsuarioEdicionForm();
        form.setTipoDocumento(usuario.getTipoDocumento());
        form.setNumeroDocumento(usuario.getNumeroDocumento());
        form.setNombre(usuario.getNombre());
        form.setApellidos(usuario.getApellidos());
        form.setCorreo(usuario.getCorreo());
        form.setCelular(usuario.getCelular());
        form.setRolId(usuario.getRol() == null ? null : usuario.getRol().getIdRol());
        form.setAreaId(usuario.getArea() == null ? null : usuario.getArea().getIdArea());
        return form;
    }

    private String mostrarFormularioEdicion(Model model, Usuario usuario, UsuarioEdicionForm form, String error) {
        model.addAttribute("usuario", usuario);
        model.addAttribute("form", form);
        model.addAttribute("roles", rolService.listarTodos());
        model.addAttribute("areas", areaService.listarTodos());
        model.addAttribute("error", error);
        return "editar-usuario";
    }
}