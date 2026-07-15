package com.taskflow.taskflow.service.impl;

import com.taskflow.taskflow.dto.NotaRapidaDTO;
import com.taskflow.taskflow.model.NotaRapida;
import com.taskflow.taskflow.model.Usuario;
import com.taskflow.taskflow.repository.NotaRapidaRepository;
import com.taskflow.taskflow.repository.UsuarioRepository;
import com.taskflow.taskflow.service.NotaRapidaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotaRapidaServiceImpl implements NotaRapidaService {

    private final NotaRapidaRepository notaRapidaRepository;
    private final UsuarioRepository usuarioRepository;

    public NotaRapidaServiceImpl(NotaRapidaRepository notaRapidaRepository, UsuarioRepository usuarioRepository) {
        this.notaRapidaRepository = notaRapidaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public List<NotaRapida> obtenerNotasPorUsuario(Long usuarioId) {
        return notaRapidaRepository.findByUsuarioIdOrderByFechaCreacionDesc(usuarioId);
    }

    @Override
    @Transactional
    public NotaRapida crearNota(NotaRapidaDTO dto, Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        NotaRapida nota = new NotaRapida();
        nota.setContenido(dto.getContenido());
        nota.setUsuario(usuario);

        return notaRapidaRepository.save(nota);
    }

    @Override
    @Transactional
    public void eliminarNota(Long notaId, Long usuarioId) {
        NotaRapida nota = notaRapidaRepository.findById(notaId)
                .orElseThrow(() -> new RuntimeException("Nota no encontrada"));

        if (!nota.getUsuario().getId().equals(usuarioId)) {
            throw new RuntimeException("No tienes permiso para eliminar esta nota");
        }

        notaRapidaRepository.delete(nota);
    }
}