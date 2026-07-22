package com.taskflow.taskflow.service;

import com.taskflow.taskflow.dto.RegistroUsuarioDTO;
import com.taskflow.taskflow.model.Usuario;

import java.util.Optional;

public interface UsuarioService {
    Usuario registrarUsuario(RegistroUsuarioDTO dto);

    Optional<Usuario> buscarPorEmail(String email);

    Usuario obtenerPorId(Long id);

    void sumarPuntos(Long usuarioId, int puntos);

    void procesarCorteDiarioRacha(Long usuarioId);

    void incrementarIntentosFallidos(Usuario usuario);

    void resetearIntentosFallidos(Usuario usuario);

    boolean desbloquearSiCorresponde(Usuario usuario);

    void guardar(Usuario usuario);
}