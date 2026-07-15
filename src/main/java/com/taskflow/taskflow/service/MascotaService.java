package com.taskflow.taskflow.service;

import com.taskflow.taskflow.model.CuponUsuario;
import com.taskflow.taskflow.model.Recompensa;

import java.util.List;

public interface MascotaService {
    String obtenerEstadoMascota(Long usuarioId);

    List<Recompensa> obtenerCatalogoPremios();

    List<CuponUsuario> obtenerCuponesDelUsuario(Long usuarioId);

    CuponUsuario canjearPremio(Long recompensaId, Long usuarioId);
}