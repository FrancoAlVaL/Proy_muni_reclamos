package com.GRQ_proyMuni.demo.controller;

import com.GRQ_proyMuni.demo.entity.Categoria;
import com.GRQ_proyMuni.demo.service.CategoriaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequestMapping("/categorias")
public class CategoriaController {

    @Autowired
    private CategoriaService categoriaService;

    @GetMapping("/lista")
    public String listarCategorias(Model model) {
        model.addAttribute("categorias", categoriaService.listarTodos());
        return "categorias/lista"; // Asumiendo que crearán esta vista o la integrarán en estadisticas
    }

    @PostMapping("/guardar")
    public String guardarCategoria(@Valid @ModelAttribute Categoria categoria, BindingResult result) {
        if (result.hasErrors()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    result.getAllErrors().get(0).getDefaultMessage());
        }
        categoria.setIdCategoria(null);
        categoriaService.guardar(categoria);
        return "redirect:/categorias/lista";
    }
}