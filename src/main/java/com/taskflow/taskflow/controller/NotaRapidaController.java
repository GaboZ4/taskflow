package com.taskflow.taskflow.controller;

import com.taskflow.taskflow.dto.NotaRapidaDTO;
import com.taskflow.taskflow.model.Usuario;
import com.taskflow.taskflow.service.NotaRapidaService;
import com.taskflow.taskflow.service.UsuarioService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
@RequestMapping("/notas")
public class NotaRapidaController {

    private final NotaRapidaService notaRapidaService;
    private final UsuarioService usuarioService;

    public NotaRapidaController(NotaRapidaService notaRapidaService, UsuarioService usuarioService) {
        this.notaRapidaService = notaRapidaService;
        this.usuarioService = usuarioService;
    }

    private Optional<Usuario> getUsuarioAutenticado(Authentication authentication) {
        if (authentication == null)
            return Optional.empty();
        return usuarioService.buscarPorEmail(authentication.getName());
    }

    @GetMapping
    public String listarNotas(Authentication authentication, Model model) {
        getUsuarioAutenticado(authentication).ifPresent(usuario -> {
            model.addAttribute("notas", notaRapidaService.obtenerNotasPorUsuario(usuario.getId()));
            model.addAttribute("nuevaNota", new NotaRapidaDTO());
        });
        return "notas/list";
    }

    @PostMapping("/crear")
    public String crearNota(@ModelAttribute("nuevaNota") NotaRapidaDTO notaDTO, Authentication authentication) {
        String email = authentication.getName();
        usuarioService.buscarPorEmail(email).ifPresent(usuario -> {
            notaRapidaService.crearNota(notaDTO, usuario.getId());
        });
        return "redirect:/notas"; // Esto te mantendrá en el dashboard
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarNota(@PathVariable("id") Long id, Authentication authentication) {
        getUsuarioAutenticado(authentication).ifPresent(usuario -> {
            notaRapidaService.eliminarNota(id, usuario.getId());
        });
        return "redirect:/notas";
    }
}