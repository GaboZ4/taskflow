package com.taskflow.taskflow.service.impl;

import com.taskflow.taskflow.dto.TareaDTO;
import com.taskflow.taskflow.model.Tarea;
import com.taskflow.taskflow.repository.CategoriaRepository;
import com.taskflow.taskflow.repository.TareaRepository;
import com.taskflow.taskflow.repository.UsuarioRepository;
import com.taskflow.taskflow.service.TareaService;
import org.springframework.stereotype.Service;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TareaServiceImpl implements TareaService {

    private final TareaRepository tareaRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;

    public TareaServiceImpl(TareaRepository tareaRepository,
            UsuarioRepository usuarioRepository,
            CategoriaRepository categoriaRepository) {
        this.tareaRepository = tareaRepository;
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    public List<Tarea> listarTareasPorUsuario(Long usuarioId) {
        return tareaRepository.findByUsuarioId(usuarioId);
    }

    @Override
    public List<Tarea> listarTareasPendientes(Long usuarioId) {
        return tareaRepository.findByUsuarioIdAndEstado(usuarioId, "PENDIENTE");
    }

    @Override
    public Tarea crearTarea(TareaDTO dto, Long usuarioId) {
        Tarea tarea = new Tarea();
        tarea.setTitulo(dto.getTitulo());
        tarea.setDescripcion(dto.getDescripcion());
        tarea.setEstado("PENDIENTE");
        tarea.setFechaVencimiento(dto.getFechaVencimiento());
        tarea.setPrioridad(dto.getPrioridad());

        usuarioRepository.findById(usuarioId).ifPresent(tarea::setUsuario);
        if (dto.getCategoriaId() != null) {
            categoriaRepository.findById(dto.getCategoriaId()).ifPresent(tarea::setCategoria);
        }

        return tareaRepository.save(tarea);
    }

    @Override
    public Tarea completarTarea(Long tareaId, Long usuarioId) {
        return tareaRepository.findById(tareaId)
                .filter(t -> t.getUsuario().getId().equals(usuarioId))
                .map(tarea -> {
                    tarea.setEstado("COMPLETADA");
                    return tareaRepository.save(tarea);
                }).orElse(null);
    }

    @Override
    public void eliminarTarea(Long tareaId, Long usuarioId) {
        tareaRepository.findById(tareaId)
                .filter(t -> t.getUsuario().getId().equals(usuarioId))
                .ifPresent(tareaRepository::delete);
    }

    @Override
    @Transactional
    public void actualizarTarea(Long id, TareaDTO dto, Long usuarioId) {
        // 1. Buscamos la tarea verificando que pertenezca al usuario para mayor
        // seguridad
        Tarea tarea = tareaRepository.findById(id)
                .filter(t -> t.getUsuario().getId().equals(usuarioId))
                .orElseThrow(() -> new RuntimeException("Tarea no encontrada o no pertenece al usuario"));

        // 2. Actualizamos los campos
        tarea.setTitulo(dto.getTitulo());
        tarea.setDescripcion(dto.getDescripcion());
        tarea.setPrioridad(dto.getPrioridad());
        tarea.setFechaVencimiento(dto.getFechaVencimiento());

        // 3. Si se envió una categoría, la buscamos y la actualizamos
        if (dto.getCategoriaId() != null) {
            categoriaRepository.findById(dto.getCategoriaId()).ifPresent(tarea::setCategoria);
        } else {
            tarea.setCategoria(null); // Opcional: permite quitar la categoría
        }

        // 4. Guardamos los cambios
        tareaRepository.save(tarea);
    }
}