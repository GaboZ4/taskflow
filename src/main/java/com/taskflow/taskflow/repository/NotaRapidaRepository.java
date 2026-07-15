package com.taskflow.taskflow.repository;

import com.taskflow.taskflow.model.NotaRapida;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotaRapidaRepository extends JpaRepository<NotaRapida, Long> {

    // Obtener las notas más recientes del usuario
    List<NotaRapida> findByUsuarioIdOrderByFechaCreacionDesc(Long usuarioId);
}