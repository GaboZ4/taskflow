package com.taskflow.taskflow.service;

import com.taskflow.taskflow.dto.TareaDTO;
import com.taskflow.taskflow.model.Tarea;
import java.util.List;

public interface TareaService {
    List<Tarea> listarTareasPorUsuario(Long usuarioId);

    List<Tarea> listarTareasPendientes(Long usuarioId);

    Tarea crearTarea(TareaDTO dto, Long usuarioId);

    Tarea completarTarea(Long tareaId, Long usuarioId);

    void eliminarTarea(Long tareaId, Long usuarioId);

    void actualizarTarea(Long id, TareaDTO dto, Long usuarioId);
}