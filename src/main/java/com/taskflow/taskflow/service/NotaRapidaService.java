package com.taskflow.taskflow.service;

import com.taskflow.taskflow.dto.NotaRapidaDTO;
import com.taskflow.taskflow.model.NotaRapida;

import java.util.List;

public interface NotaRapidaService {
    List<NotaRapida> obtenerNotasPorUsuario(Long usuarioId);

    NotaRapida crearNota(NotaRapidaDTO dto, Long usuarioId);

    void eliminarNota(Long notaId, Long usuarioId);
}