package com.taskflow.taskflow.controller;

import com.taskflow.taskflow.dto.RegistroUsuarioDTO;
import com.taskflow.taskflow.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.WebAttributes;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/")
    public String redirigirAInicio() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String mostrarLogin(
            @RequestParam(value = "error", required = false) String error,
            HttpServletRequest request,
            Model model) {

        if (error != null) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                AuthenticationException ex = (AuthenticationException) session
                        .getAttribute(WebAttributes.AUTHENTICATION_EXCEPTION);

                if (ex != null) {
                    // Si el error es credenciales erróneas, traducimos a español
                    if (ex instanceof BadCredentialsException) {
                        model.addAttribute("errorMessage", "Correo o contraseña incorrectos.");
                    } else {
                        // Para LockedException (cuenta bloqueada), enviamos el mensaje dinámico con los
                        // minutos
                        model.addAttribute("errorMessage", ex.getMessage());
                    }
                }
            }
        }

        return "auth/login";
    }

    @GetMapping("/registro")
    public String mostrarRegistro(Model model) {
        model.addAttribute("usuarioDTO", new RegistroUsuarioDTO());
        return "auth/registro";
    }

    @PostMapping("/registro")
    public String registrarUsuario(@ModelAttribute("usuarioDTO") RegistroUsuarioDTO dto, Model model) {
        try {
            usuarioService.registrarUsuario(dto);
            return "redirect:/login?exito";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "auth/registro";
        }
    }
}