package com.taskflow.taskflow.controller;

import com.taskflow.taskflow.model.Usuario;
import com.taskflow.taskflow.service.MascotaService;
import com.taskflow.taskflow.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/mascota")
public class MascotaController {

    private final MascotaService mascotaService;
    private final UsuarioService usuarioService;

    public MascotaController(MascotaService mascotaService, UsuarioService usuarioService) {
        this.mascotaService = mascotaService;
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String verMascotaYPremios(Model model) {
        Long usuarioId = 1L;
        Usuario usuario = usuarioService.obtenerPorId(usuarioId);

        model.addAttribute("usuario", usuario);
        model.addAttribute("estadoMascota", mascotaService.obtenerEstadoMascota(usuarioId));
        model.addAttribute("catalogo", mascotaService.obtenerCatalogoPremios());
        model.addAttribute("misCupones", mascotaService.obtenerCuponesDelUsuario(usuarioId));

        return "mascota";
    }

    @PostMapping("/canjear/{recompensaId}")
    public String canjearPremio(@PathVariable("recompensaId") Long recompensaId, Model model) {
        Long usuarioId = 1L;
        try {
            mascotaService.canjearPremio(recompensaId, usuarioId);
            return "redirect:/mascota?exito";
        } catch (Exception e) {
            return "redirect:/mascota?error=" + e.getMessage();
        }
    }
}