package com.GRQ_proyMuni.demo.controller;

import com.GRQ_proyMuni.demo.entity.TipoDocumento;
import com.GRQ_proyMuni.demo.service.TipoDocumentoService;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequestMapping("/tipos-documento")
public class TipoDocumentoController {

    @Autowired
    private TipoDocumentoService tipoDocumentoService;

    @GetMapping("/lista")
    public String listarTiposDocumento(Model model) {
        model.addAttribute("tiposDocumento", tipoDocumentoService.listarTodos());
        return "tipos-documento/lista";
    }

    @PostMapping("/guardar")
    public String guardarTipoDocumento(@Valid @ModelAttribute TipoDocumento tipoDocumento, BindingResult result) {
        if (result.hasErrors()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    result.getAllErrors().get(0).getDefaultMessage());
        }
        tipoDocumento.setIdTipoDocumento(null);
        tipoDocumentoService.guardar(tipoDocumento);
        return "redirect:/tipos-documento/lista";
    }
}