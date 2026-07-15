package com.taskflow.taskflow.controller;

import com.taskflow.taskflow.dto.NotaRapidaDTO;
import com.taskflow.taskflow.service.NotaRapidaService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/notas")
public class NotaRapidaController {

    private final NotaRapidaService notaRapidaService;

    public NotaRapidaController(NotaRapidaService notaRapidaService) {
        this.notaRapidaService = notaRapidaService;
    }

    @PostMapping("/crear")
    public String crearNota(@ModelAttribute("nuevaNota") NotaRapidaDTO dto) {
        Long usuarioId = 1L;
        notaRapidaService.crearNota(dto, usuarioId);
        return "redirect:/";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarNota(@PathVariable("id") Long id) {
        Long usuarioId = 1L;
        notaRapidaService.eliminarNota(id, usuarioId);
        return "redirect:/";
    }
}