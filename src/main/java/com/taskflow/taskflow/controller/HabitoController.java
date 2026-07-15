package com.taskflow.taskflow.controller;

import com.taskflow.taskflow.dto.HabitoDTO;
import com.taskflow.taskflow.service.HabitoService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/habitos")
public class HabitoController {

    private final HabitoService habitoService;

    public HabitoController(HabitoService habitoService) {
        this.habitoService = habitoService;
    }

    @PostMapping("/crear")
    public String crearHabito(@ModelAttribute("nuevoHabito") HabitoDTO dto) {
        Long usuarioId = 1L;
        habitoService.crearHabitoPersonalizado(dto, usuarioId);
        return "redirect:/";
    }

    @PostMapping("/marcar/{id}")
    public String marcarHabito(@PathVariable("id") Long id) {
        Long usuarioId = 1L;
        habitoService.marcarHabitoComoCompletadoHoy(id, usuarioId);
        return "redirect:/";
    }
}