package com.taskflow.taskflow.repository;

import com.taskflow.taskflow.model.Tarea;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TareaRepository extends JpaRepository<Tarea, Long> {

    List<Tarea> findByUsuarioId(Long usuarioId);

    List<Tarea> findByUsuarioIdAndEstado(Long usuarioId, String estado);

    // Para obtener tareas pendientes ordenadas por la fecha más cercana a vencer
    List<Tarea> findByUsuarioIdAndEstadoOrderByFechaVencimientoAsc(Long usuarioId, String estado);

    // Para la lógica de alertas/recordatorios (tareas que vencen pronto)
    List<Tarea> findByUsuarioIdAndEstadoAndFechaVencimientoBetween(
            Long usuarioId, String estado, LocalDateTime inicio, LocalDateTime fin);
}