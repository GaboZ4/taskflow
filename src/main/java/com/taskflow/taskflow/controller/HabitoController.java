package com.taskflow.taskflow.controller;

import com.taskflow.taskflow.dto.HabitoDTO;
import com.taskflow.taskflow.model.Habito;
import com.taskflow.taskflow.model.Usuario;
import com.taskflow.taskflow.service.HabitoService;
import com.taskflow.taskflow.service.UsuarioService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/habitos")
public class HabitoController {

    private final HabitoService habitoService;
    private final UsuarioService usuarioService;

    public HabitoController(HabitoService habitoService, UsuarioService usuarioService) {
        this.habitoService = habitoService;
        this.usuarioService = usuarioService;
    }

    private Optional<Usuario> getUsuarioAutenticado(Authentication authentication) {
        if (authentication == null)
            return Optional.empty();
        return usuarioService.buscarPorEmail(authentication.getName());
    }

    @GetMapping
    public String listarHabitos(Authentication authentication, Model model) {
        getUsuarioAutenticado(authentication).ifPresent(usuario -> {

            List<Habito> habitos = habitoService.obtenerHabitosDisponibles(usuario.getId());
            LocalDate hoy = LocalDate.now();
            for (Habito habito : habitos) {
                boolean completado = habitoService.estaCompletadoHoy(habito.getId(), usuario.getId(), hoy);
                habito.setCompletadoHoy(completado);
            }

            model.addAttribute("habitos", habitos);
            model.addAttribute("nuevoHabito", new HabitoDTO());
        });
        return "habitos/list";
    }

    @PostMapping("/crear")
    public String crearHabito(@ModelAttribute("nuevoHabito") HabitoDTO dto, Authentication authentication) {
        getUsuarioAutenticado(authentication).ifPresent(usuario -> {
            habitoService.crearHabitoPersonalizado(dto, usuario.getId());
        });
        return "redirect:/habitos";
    }

    @PostMapping("/registrar/{id}")
    public String registrarCumplimiento(@PathVariable("id") Long habitoId, Authentication authentication) {
        getUsuarioAutenticado(authentication).ifPresent(usuario -> {
            habitoService.marcarHabitoComoCompletadoHoy(habitoId, usuario.getId());
        });
        return "redirect:/habitos";
    }
}