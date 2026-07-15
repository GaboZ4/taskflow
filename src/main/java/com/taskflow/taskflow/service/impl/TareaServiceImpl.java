package com.taskflow.taskflow.service.impl;

import com.taskflow.taskflow.dto.TareaDTO;
import com.taskflow.taskflow.model.Categoria;
import com.taskflow.taskflow.model.Tarea;
import com.taskflow.taskflow.model.Usuario;
import com.taskflow.taskflow.repository.CategoriaRepository;
import com.taskflow.taskflow.repository.TareaRepository;
import com.taskflow.taskflow.repository.UsuarioRepository;
import com.taskflow.taskflow.service.TareaService;
import com.taskflow.taskflow.service.UsuarioService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TareaServiceImpl implements TareaService {

    private final TareaRepository tareaRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final UsuarioService usuarioService;

    public TareaServiceImpl(TareaRepository tareaRepository,
            UsuarioRepository usuarioRepository,
            CategoriaRepository categoriaRepository,
            UsuarioService usuarioService) {
        this.tareaRepository = tareaRepository;
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.usuarioService = usuarioService;
    }

    @Override
    public List<Tarea> listarTareasPorUsuario(Long usuarioId) {
        return tareaRepository.findByUsuarioId(usuarioId);
    }

    @Override
    public List<Tarea> listarTareasPendientes(Long usuarioId) {
        return tareaRepository.findByUsuarioIdAndEstadoOrderByFechaVencimientoAsc(usuarioId, "PENDIENTE");
    }

    @Override
    @Transactional
    public Tarea crearTarea(TareaDTO dto, Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Categoria categoria = null;
        if (dto.getCategoriaId() != null) {
            categoria = categoriaRepository.findById(dto.getCategoriaId()).orElse(null);
        }

        Tarea tarea = new Tarea();
        tarea.setTitulo(dto.getTitulo());
        tarea.setDescripcion(dto.getDescripcion());
        tarea.setFechaVencimiento(dto.getFechaVencimiento());
        tarea.setPrioridad(dto.getPrioridad() != null ? dto.getPrioridad() : "MEDIA");
        tarea.setEstado("PENDIENTE");
        tarea.setUsuario(usuario);
        tarea.setCategoria(categoria);

        return tareaRepository.save(tarea);
    }

    @Override
    @Transactional
    public Tarea completarTarea(Long tareaId, Long usuarioId) {
        Tarea tarea = tareaRepository.findById(tareaId)
                .orElseThrow(() -> new RuntimeException("Tarea no encontrada"));

        if (!tarea.getUsuario().getId().equals(usuarioId)) {
            throw new RuntimeException("Acceso denegado a la tarea");
        }

        if ("PENDIENTE".equals(tarea.getEstado())) {
            tarea.setEstado("COMPLETADA");
            // Otorgar 10 puntos al usuario por completar la tarea
            usuarioService.sumarPuntos(usuarioId, 10);
        }

        return tareaRepository.save(tarea);
    }

    @Override
    @Transactional
    public void eliminarTarea(Long tareaId, Long usuarioId) {
        Tarea tarea = tareaRepository.findById(tareaId)
                .orElseThrow(() -> new RuntimeException("Tarea no encontrada"));

        if (!tarea.getUsuario().getId().equals(usuarioId)) {
            throw new RuntimeException("Acceso denegado a la tarea");
        }

        tareaRepository.delete(tarea);
    }
}