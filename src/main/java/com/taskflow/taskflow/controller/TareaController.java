package com.taskflow.taskflow.controller;

import com.taskflow.taskflow.dto.TareaDTO;
import com.taskflow.taskflow.model.Usuario;
import com.taskflow.taskflow.repository.CategoriaRepository;
import com.taskflow.taskflow.service.TareaService;
import com.taskflow.taskflow.service.UsuarioService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.Optional;

@Controller
@RequestMapping("/tareas")
public class TareaController {

    private final TareaService tareaService;
    private final CategoriaRepository categoriaRepository;
    private final UsuarioService usuarioService;

    public TareaController(TareaService tareaService,
            CategoriaRepository categoriaRepository,
            UsuarioService usuarioService) {
        this.tareaService = tareaService;
        this.categoriaRepository = categoriaRepository;
        this.usuarioService = usuarioService;
    }

    private Optional<Usuario> getUsuarioAutenticado(Authentication authentication) {
        return (authentication == null) ? Optional.empty() : usuarioService.buscarPorEmail(authentication.getName());
    }

    @GetMapping
    public String listarTareas(Authentication authentication, Model model) {
        getUsuarioAutenticado(authentication).ifPresent(usuario -> {
            model.addAttribute("tareas", tareaService.listarTareasPorUsuario(usuario.getId()));
            model.addAttribute("nuevaTarea", new TareaDTO());
            model.addAttribute("categorias", categoriaRepository.findAll());
        });
        return "tareas/list";
    }

    @PostMapping("/crear")
    public String crearTarea(@ModelAttribute("nuevaTarea") TareaDTO dto, Authentication authentication) {
        getUsuarioAutenticado(authentication).ifPresent(usuario -> {
            tareaService.crearTarea(dto, usuario.getId());
        });
        return "redirect:/tareas";
    }

    // --- MÉTODO CORREGIDO ---
    // Quitamos @RequestParam Long id porque el ID ya viene dentro del DTO
    // Quitamos ("tarea") del ModelAttribute para que Spring mapee los parámetros
    // directamente
    @PostMapping("/editar")
    public String editarTarea(@ModelAttribute("tarea") TareaDTO dto, Authentication authentication) {
        getUsuarioAutenticado(authentication).ifPresent(usuario -> {
            tareaService.actualizarTarea(dto.getId(), dto, usuario.getId());
        });
        return "redirect:/tareas";
    }

    @PostMapping("/completar/{id}")
    public String completarTarea(@PathVariable("id") Long tareaId, Authentication authentication) {
        getUsuarioAutenticado(authentication).ifPresent(usuario -> {
            tareaService.completarTarea(tareaId, usuario.getId());
        });
        return "redirect:/tareas";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarTarea(@PathVariable("id") Long tareaId, Authentication authentication) {
        getUsuarioAutenticado(authentication).ifPresent(usuario -> {
            tareaService.eliminarTarea(tareaId, usuario.getId());
        });
        return "redirect:/tareas";
    }
}