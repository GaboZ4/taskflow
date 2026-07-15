package com.taskflow.taskflow.controller;

import com.taskflow.taskflow.dto.TareaDTO;
import com.taskflow.taskflow.service.TareaService;
import com.taskflow.taskflow.repository.CategoriaRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/tareas")
public class TareaController {

    private final TareaService tareaService;
    private final CategoriaRepository categoriaRepository;

    public TareaController(TareaService tareaService, CategoriaRepository categoriaRepository) {
        this.tareaService = tareaService;
        this.categoriaRepository = categoriaRepository;
    }

    @GetMapping
    public String listarTareas(Model model) {
        Long usuarioId = 1L;
        model.addAttribute("tareas", tareaService.listarTareasPorUsuario(usuarioId));
        model.addAttribute("nuevaTarea", new TareaDTO());
        model.addAttribute("categorias", categoriaRepository.findAll());
        return "tareas";
    }

    @PostMapping("/crear")
    public String crearTarea(@ModelAttribute("nuevaTarea") TareaDTO dto) {
        Long usuarioId = 1L;
        tareaService.crearTarea(dto, usuarioId);
        return "redirect:/tareas";
    }

    @PostMapping("/completar/{id}")
    public String completarTarea(@PathVariable("id") Long tareaId) {
        Long usuarioId = 1L;
        tareaService.completarTarea(tareaId, usuarioId);
        return "redirect:/tareas";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarTarea(@PathVariable("id") Long tareaId) {
        Long usuarioId = 1L;
        tareaService.eliminarTarea(tareaId, usuarioId);
        return "redirect:/tareas";
    }
}