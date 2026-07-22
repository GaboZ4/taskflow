package com.taskflow.taskflow.controller;

import com.taskflow.taskflow.model.Usuario;
import com.taskflow.taskflow.service.CuponService;
import com.taskflow.taskflow.service.UsuarioService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/mascota")
public class MascotaController {

    private final UsuarioService usuarioService;
    private final CuponService cuponService; // 🎁 Inyectamos el servicio de cupones

    public MascotaController(UsuarioService usuarioService, CuponService cuponService) {
        this.usuarioService = usuarioService;
        this.cuponService = cuponService;
    }

    private Optional<Usuario> getUsuarioAutenticado(Authentication authentication) {
        if (authentication == null)
            return Optional.empty();
        return usuarioService.buscarPorEmail(authentication.getName());
    }

    @GetMapping
    public String verMascota(Authentication authentication, Model model) {
        getUsuarioAutenticado(authentication).ifPresent(usuario -> {
            model.addAttribute("usuario", usuario);

            // Lógica de imágenes
            LocalDate ultimaFecha = usuario.getFechaUltimaRacha();
            long dias = (ultimaFecha == null) ? 4 : ChronoUnit.DAYS.between(ultimaFecha, LocalDate.now());

            String estadoMascota;
            String estadoImagen;
            if (dias <= 1) {
                estadoMascota = "Florecido";
                estadoImagen = "a1.png";
            } else if (dias == 2) {
                estadoMascota = "Mediano";
                estadoImagen = "a2.png";
            } else if (dias == 3) {
                estadoMascota = "Solo ramas";
                estadoImagen = "a3.png";
            } else {
                estadoMascota = "Tronco seco";
                estadoImagen = "a4.png";
            }

            model.addAttribute("estadoMascota", estadoMascota);
            model.addAttribute("estadoImagen", estadoImagen);

            // 🎁 Carga de datos para los cupones de racha
            model.addAttribute("todosLosCupones", cuponService.listarTodos());
            model.addAttribute("idsCuponesReclamados", cuponService.obtenerCuponesDeUsuario(usuario.getId()).stream()
                    .map(uc -> uc.getCupon().getId())
                    .collect(Collectors.toList()));
        });
        return "mascota/index";
    }

    @PostMapping("/tienda/comprar-escudo")
    public String comprarEscudo(Authentication authentication, RedirectAttributes redirectAttributes) {
        getUsuarioAutenticado(authentication).ifPresent(usuario -> {
            int costo = 70;
            if (usuario.getPuntos() >= costo) {
                usuario.setPuntos(usuario.getPuntos() - costo);
                usuario.setEscudosRacha(usuario.getEscudosRacha() + 1);
                usuarioService.guardar(usuario);
                redirectAttributes.addFlashAttribute("mensaje", "¡Compra exitosa! Has ganado un escudo.");
            } else {
                redirectAttributes.addFlashAttribute("error", "No tienes suficientes puntos. Necesitas 70.");
            }
        });
        return "redirect:/mascota";
    }

    // 🎁 NUEVA RUTA: Para reclamar los cupones basados en racha
    @PostMapping("/cupones/reclamar")
    public String reclamarCupon(@RequestParam Long cuponId, Authentication authentication,
            RedirectAttributes redirectAttributes) {
        getUsuarioAutenticado(authentication).ifPresent(usuario -> {
            boolean exito = cuponService.reclamarCupon(usuario, cuponId);
            if (exito) {
                redirectAttributes.addFlashAttribute("mensajeExito",
                        "¡Cupón desbloqueado con éxito! Tu racha sigue intacta.");
            } else {
                redirectAttributes.addFlashAttribute("mensajeError",
                        "No cumples con los días de racha necesarios o ya lo has reclamado.");
            }
        });
        return "redirect:/mascota";
    }

    @PostMapping("/alimentar")
    public String alimentarMascota(Authentication authentication) {
        getUsuarioAutenticado(authentication).ifPresent(usuario -> {
            // Lógica para alimentar
        });
        return "redirect:/mascota";
    }
}