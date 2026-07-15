package com.taskflow.taskflow.controller;

import com.taskflow.taskflow.dto.NotaRapidaDTO;
import com.taskflow.taskflow.model.Usuario;
import com.taskflow.taskflow.service.HabitoService;
import com.taskflow.taskflow.service.NotaRapidaService;
import com.taskflow.taskflow.service.TareaService;
import com.taskflow.taskflow.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final UsuarioService usuarioService;
    private final TareaService tareaService;
    private final NotaRapidaService notaRapidaService;
    private final HabitoService habitoService;

    public HomeController(UsuarioService usuarioService,
            TareaService tareaService,
            NotaRapidaService notaRapidaService,
            HabitoService habitoService) {
        this.usuarioService = usuarioService;
        this.tareaService = tareaService;
        this.notaRapidaService = notaRapidaService;
        this.habitoService = habitoService;
    }

    @GetMapping("/")
    public String index(Model model) {
        // ID temporal 1L simular el usuario logueado actualmente
        Long usuarioIdActual = 1L;

        try {
            Usuario usuario = usuarioService.obtenerPorId(usuarioIdActual);
            model.addAttribute("usuario", usuario);
            model.addAttribute("tareasPendientes", tareaService.listarTareasPendientes(usuarioIdActual));
            model.addAttribute("notas", notaRapidaService.obtenerNotasPorUsuario(usuarioIdActual));
            model.addAttribute("nuevaNota", new NotaRapidaDTO());
            model.addAttribute("habitos", habitoService.obtenerHabitosDisponibles(usuarioIdActual));
        } catch (Exception e) {
            // Manejo por si el usuario aún no existe en DB
            model.addAttribute("error", "Por favor registra un usuario primero.");
        }

        return "index";
    }
}