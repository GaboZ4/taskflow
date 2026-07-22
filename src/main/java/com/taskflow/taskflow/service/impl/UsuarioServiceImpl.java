package com.taskflow.taskflow.service.impl;

import com.taskflow.taskflow.dto.RegistroUsuarioDTO;
import com.taskflow.taskflow.model.Usuario;
import com.taskflow.taskflow.repository.UsuarioRepository;
import com.taskflow.taskflow.service.UsuarioService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    public static final int MAX_INTENTOS_FALLIDOS = 3;
    private static final long TIEMPO_BLOQUEO_MINUTOS = 5;

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Usuario registrarUsuario(RegistroUsuarioDTO dto) {
        if (usuarioRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("El correo ya está registrado");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(dto.getNombre());
        usuario.setEmail(dto.getEmail());
        usuario.setPassword(passwordEncoder.encode(dto.getPassword()));
        usuario.setRol("ROLE_USER");
        usuario.setRachaActual(0);
        usuario.setRachaMaxima(0);
        usuario.setPuntos(0);
        usuario.setEscudosRacha(2);
        usuario.setFechaRegistro(LocalDateTime.now());

        // Inicializar seguridad
        usuario.setIntentosFallidos(0);
        usuario.setCuentaBloqueada(false);
        usuario.setTiempoBloqueo(null);

        return usuarioRepository.save(usuario);
    }

    @Override
    public Optional<Usuario> buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }

    @Override
    public Usuario obtenerPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado con ID: " + id));
    }

    @Override
    public void sumarPuntos(Long usuarioId, int puntos) {
        Usuario usuario = obtenerPorId(usuarioId);
        int puntosActuales = usuario.getPuntos() != null ? usuario.getPuntos() : 0;
        usuario.setPuntos(puntosActuales + puntos);
        usuarioRepository.save(usuario);
    }

    @Override
    public void procesarCorteDiarioRacha(Long usuarioId) {
        Usuario usuario = obtenerPorId(usuarioId);
        // Lógica de racha si aplica
        usuarioRepository.save(usuario);
    }

    // 🔒 LÓGICA DE SEGURIDAD Y BLOQUEO

    @Override
    public void incrementarIntentosFallidos(Usuario usuario) {
        int nuevosIntentos = usuario.getIntentosFallidos() + 1;
        usuario.setIntentosFallidos(nuevosIntentos);

        if (nuevosIntentos >= MAX_INTENTOS_FALLIDOS) {
            usuario.setCuentaBloqueada(true);
            usuario.setTiempoBloqueo(LocalDateTime.now().plusMinutes(TIEMPO_BLOQUEO_MINUTOS));
        }
        usuarioRepository.save(usuario);
    }

    @Override
    public void resetearIntentosFallidos(Usuario usuario) {
        usuario.setIntentosFallidos(0);
        usuario.setCuentaBloqueada(false);
        usuario.setTiempoBloqueo(null);
        usuarioRepository.save(usuario);
    }

    @Override
    public boolean desbloquearSiCorresponde(Usuario usuario) {
        if (usuario.isCuentaBloqueada() && usuario.getTiempoBloqueo() != null) {
            if (LocalDateTime.now().isAfter(usuario.getTiempoBloqueo())) {
                resetearIntentosFallidos(usuario);
                return true; // Desbloqueado exitosamente tras pasar los 5 minutos
            }
        }
        return !usuario.isCuentaBloqueada();
    }

    @Override
    public void guardar(Usuario usuario) {
        usuarioRepository.save(usuario);
    }
}