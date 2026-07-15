package com.taskflow.taskflow.repository;

import com.taskflow.taskflow.model.Habito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HabitoRepository extends JpaRepository<Habito, Long> {

    // Obtiene tanto los hábitos globales del sistema (usuario_id es NULL) como los
    // propios del usuario
    List<Habito> findByUsuarioIdIsNullOrUsuarioId(Long usuarioId);
}