package com.GRQ_proyMuni.demo.controller;

import com.GRQ_proyMuni.demo.entity.Estado;
import com.GRQ_proyMuni.demo.service.EstadoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequestMapping("/estados")
public class EstadoController {

    @Autowired
    private EstadoService estadoService;

    @GetMapping("/lista")
    public String listarEstados(Model model) {
        model.addAttribute("estados", estadoService.listarTodos());
        return "estados/lista"; 
    }

    @PostMapping("/guardar")
    public String guardarEstado(@Valid @ModelAttribute Estado estado, BindingResult result) {
        if (result.hasErrors()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    result.getAllErrors().get(0).getDefaultMessage());
        }
        estado.setIdEstado(null);
        estadoService.guardar(estado);
        return "redirect:/estados/lista";
    }
}