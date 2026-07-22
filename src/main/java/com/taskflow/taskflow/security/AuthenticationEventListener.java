package com.taskflow.taskflow.security;

import com.taskflow.taskflow.model.Usuario;
import com.taskflow.taskflow.service.UsuarioService;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class AuthenticationEventListener {

    private final UsuarioService usuarioService;

    public AuthenticationEventListener(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @EventListener
    public void onAuthenticationFailure(AuthenticationFailureBadCredentialsEvent event) {
        String email = event.getAuthentication().getName();
        Optional<Usuario> usuarioOpt = usuarioService.buscarPorEmail(email);

        usuarioOpt.ifPresent(usuario -> {
            if (!usuario.isCuentaBloqueada()) {
                usuarioService.incrementarIntentosFallidos(usuario);
            }
        });
    }

    @EventListener
    public void onAuthenticationSuccess(AuthenticationSuccessEvent event) {
        String email = event.getAuthentication().getName();
        Optional<Usuario> usuarioOpt = usuarioService.buscarPorEmail(email);

        usuarioOpt.ifPresent(usuario -> {
            if (usuario.getIntentosFallidos() > 0) {
                usuarioService.resetearIntentosFallidos(usuario);
            }
        });
    }
}