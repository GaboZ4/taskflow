package com.taskflow.taskflow.service.impl;

import com.taskflow.taskflow.dto.RegistroUsuarioDTO;
import com.taskflow.taskflow.model.Usuario;
import com.taskflow.taskflow.repository.UsuarioRepository;
import com.taskflow.taskflow.service.UsuarioService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public Usuario registrarUsuario(RegistroUsuarioDTO dto) {
        if (usuarioRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("El email ya está registrado.");
        }
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new RuntimeException("Las contraseñas no coinciden.");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(dto.getNombre());
        usuario.setEmail(dto.getEmail());
        // Encriptamos la contraseña antes de guardar
        usuario.setPassword(passwordEncoder.encode(dto.getPassword()));
        usuario.setRol("ROLE_USER");
        usuario.setRachaActual(0);
        usuario.setRachaMaxima(0);
        usuario.setPuntos(0);
        usuario.setEscudosRacha(2);

        return usuarioRepository.save(usuario);
    }

    @Override
    public Optional<Usuario> buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }

    @Override
    public Usuario obtenerPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: " + id));
    }

    @Override
    @Transactional
    public void sumarPuntos(Long usuarioId, int puntos) {
        Usuario usuario = obtenerPorId(usuarioId);
        usuario.setPuntos(usuario.getPuntos() + puntos);
        usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public void procesarCorteDiarioRacha(Long usuarioId) {
        Usuario usuario = obtenerPorId(usuarioId);
        if (usuario.getEscudosRacha() > 0) {
            usuario.setEscudosRacha(usuario.getEscudosRacha() - 1);
        } else {
            usuario.setRachaActual(0);
        }
        usuarioRepository.save(usuario);
    }
}