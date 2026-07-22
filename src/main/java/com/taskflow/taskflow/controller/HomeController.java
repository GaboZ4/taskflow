package com.taskflow.taskflow.controller;

import com.taskflow.taskflow.dto.NotaRapidaDTO;
import com.taskflow.taskflow.dto.TareaDTO;
import com.taskflow.taskflow.repository.CategoriaRepository;
import com.taskflow.taskflow.service.NotaRapidaService;
import com.taskflow.taskflow.service.TareaService;
import com.taskflow.taskflow.service.UsuarioService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final UsuarioService usuarioService;
    private final TareaService tareaService;
    private final NotaRapidaService notaRapidaService;
    private final CategoriaRepository categoriaRepository;

    public HomeController(UsuarioService usuarioService,
            TareaService tareaService,
            NotaRapidaService notaRapidaService,
            CategoriaRepository categoriaRepository) {
        this.usuarioService = usuarioService;
        this.tareaService = tareaService;
        this.notaRapidaService = notaRapidaService;
        this.categoriaRepository = categoriaRepository;
    }

    @GetMapping("/dashboard")
    public String index(Authentication authentication, Model model) {
        // Validación básica de seguridad
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        String email = authentication.getName();

        // 🚀 AQUÍ ESTÁ EL TRUCO: Si es el admin, lo mandamos directo a su panel
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authRole -> authRole.getAuthority().equals("ROLE_ADMIN"))
                || "admin@gmail.com".equalsIgnoreCase(email);

        if (isAdmin) {
            return "redirect:/admin/usuarios";
        }

        // Carga de datos para el dashboard de usuarios normales
        usuarioService.buscarPorEmail(email).ifPresent(usuario -> {
            model.addAttribute("usuario", usuario);
            model.addAttribute("tareasPendientes", tareaService.listarTareasPendientes(usuario.getId()));
            model.addAttribute("notas", notaRapidaService.obtenerNotasPorUsuario(usuario.getId()));

            // Objetos para los formularios (modales)
            model.addAttribute("nuevaNota", new NotaRapidaDTO());
            model.addAttribute("nuevaTarea", new TareaDTO());
            model.addAttribute("categorias", categoriaRepository.findAll());
        });

        return "index";
    }
}