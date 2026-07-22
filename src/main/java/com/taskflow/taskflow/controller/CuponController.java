package com.taskflow.taskflow.controller;

import com.taskflow.taskflow.model.Cupon;
import com.taskflow.taskflow.model.Usuario;
import com.taskflow.taskflow.model.UsuarioCupon;
import com.taskflow.taskflow.service.CuponService;
import com.taskflow.taskflow.service.UsuarioService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.stream.Collectors;

@Controller
public class CuponController {

    private final CuponService cuponService;
    private final UsuarioService usuarioService;

    public CuponController(CuponService cuponService, UsuarioService usuarioService) {
        this.cuponService = cuponService;
        this.usuarioService = usuarioService;
    }

    @GetMapping("/cupones")
    public String verCupones(Authentication authentication, Model model) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        String email = authentication.getName();
        Usuario usuario = usuarioService.buscarPorEmail(email).orElse(null);

        if (usuario == null) {
            return "redirect:/login";
        }

        // 1. Todos los cupones disponibles en el sistema
        List<Cupon> todosLosCupones = cuponService.listarTodos();

        // 2. Cupones que el usuario ya ha reclamado
        List<UsuarioCupon> misCuponesReclamados = cuponService.obtenerCuponesDeUsuario(usuario.getId());

        // Extraemos solo los IDs de los cupones ya reclamados para facilitar la
        // validación en la vista
        List<Long> idsCuponesReclamados = misCuponesReclamados.stream()
                .map(uc -> uc.getCupon().getId())
                .collect(Collectors.toList());

        model.addAttribute("usuario", usuario);
        model.addAttribute("todosLosCupones", todosLosCupones);
        model.addAttribute("idsCuponesReclamados", idsCuponesReclamados);
        model.addAttribute("misCuponesReclamados", misCuponesReclamados);

        return "cupones/index"; // Apunta a tu carpeta templates/cupones/index.html
    }

    @PostMapping("/cupones/reclamar")
    public String reclamarCupon(@RequestParam Long cuponId, Authentication authentication,
            RedirectAttributes redirectAttributes) {
        String email = authentication.getName();
        Usuario usuario = usuarioService.buscarPorEmail(email).orElse(null);

        if (usuario != null) {
            boolean exito = cuponService.reclamarCupon(usuario, cuponId);
            if (exito) {
                redirectAttributes.addFlashAttribute("mensajeExito",
                        "¡Cupón desbloqueado con éxito! Tu racha sigue intacta.");
            } else {
                redirectAttributes.addFlashAttribute("mensajeError",
                        "No cumples con los días de racha necesarios o ya lo reclamaste.");
            }
        }
        return "redirect:/mascota"; // O la ruta donde esté tu árbol
    }
}