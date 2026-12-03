package com.GRQ_proyMuni.demo.controller;

import com.GRQ_proyMuni.demo.entity.Rol;
import com.GRQ_proyMuni.demo.service.RolService;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequestMapping("/roles")
public class RolController {

    @Autowired
    private RolService rolService;

    @GetMapping("/lista")
    public String listarRoles(Model model) {
        model.addAttribute("roles", rolService.listarTodos());
        return "roles/lista";
    }

    @PostMapping("/guardar")
    public String guardarRol(@Valid @ModelAttribute Rol rol, BindingResult result) {
        if (result.hasErrors()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    result.getAllErrors().get(0).getDefaultMessage());
        }
        rol.setIdRol(null);
        rolService.guardar(rol);
        return "redirect:/roles/lista";
    }
}