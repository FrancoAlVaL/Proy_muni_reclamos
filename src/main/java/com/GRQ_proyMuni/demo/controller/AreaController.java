package com.GRQ_proyMuni.demo.controller;

import com.GRQ_proyMuni.demo.entity.Area;
import com.GRQ_proyMuni.demo.service.AreaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequestMapping("/areas")
public class AreaController {

    @Autowired
    private AreaService areaService;

    @GetMapping("/lista")
    public String listarAreas(Model model) {
        model.addAttribute("areas", areaService.listarTodos());
        return "areas/lista"; 
    }

    @PostMapping("/guardar")
    public String guardarArea(@Valid @ModelAttribute Area area, BindingResult result) {
        if (result.hasErrors()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    result.getAllErrors().get(0).getDefaultMessage());
        }
        area.setIdArea(null);
        areaService.guardar(area);
        return "redirect:/areas/lista";
    }
}
