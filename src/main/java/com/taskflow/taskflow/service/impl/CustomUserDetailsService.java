package com.taskflow.taskflow.service.impl;

import com.taskflow.taskflow.model.Usuario;
import com.taskflow.taskflow.repository.UsuarioRepository;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public CustomUserDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado con email: " + email));

        // 1. Desbloquear automáticamente si pasaron los 5 minutos
        if (usuario.isCuentaBloqueada() && usuario.getTiempoBloqueo() != null) {
            if (LocalDateTime.now().isAfter(usuario.getTiempoBloqueo())) {
                usuario.setCuentaBloqueada(false);
                usuario.setIntentosFallidos(0);
                usuario.setTiempoBloqueo(null);
                usuarioRepository.save(usuario);
            }
        }

        // 2. Si sigue bloqueado, calcular tiempo restante y lanzar mensaje
        // personalizado
        if (usuario.isCuentaBloqueada()) {
            LocalDateTime horaDesbloqueo = usuario.getTiempoBloqueo();

            // Calculamos minutos restantes (mínimo 1 minuto)
            long minutosRestantes = 1;
            if (horaDesbloqueo != null) {
                minutosRestantes = Duration.between(LocalDateTime.now(), horaDesbloqueo).toMinutes() + 1;
                if (minutosRestantes < 1)
                    minutosRestantes = 1;
            }

            // Formatear la hora en HH:mm (ejemplo: 15:45)
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
            String horaFormateada = horaDesbloqueo != null ? horaDesbloqueo.format(formatter) : "";

            throw new LockedException(
                    String.format("Tu cuenta ha sido bloqueada. Inténtalo de nuevo en %d minuto(s) (a las %s).",
                            minutosRestantes, horaFormateada));
        }

        return User.builder()
                .username(usuario.getEmail())
                .password(usuario.getPassword())
                .roles("USER")
                .build();
    }
}