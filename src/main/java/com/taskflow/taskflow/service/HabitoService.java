package com.taskflow.taskflow.service;

import com.taskflow.taskflow.dto.HabitoDTO;
import com.taskflow.taskflow.model.Habito;

import java.time.LocalDate;
import java.util.List;

public interface HabitoService {

    List<Habito> obtenerHabitosDisponibles(Long usuarioId);

    Habito crearHabitoPersonalizado(HabitoDTO dto, Long usuarioId);

    boolean marcarHabitoComoCompletadoHoy(Long habitoId, Long usuarioId);

    boolean estaCompletadoHoy(Long habitoId, Long usuarioId, LocalDate fecha);
}