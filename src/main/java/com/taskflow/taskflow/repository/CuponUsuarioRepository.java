package com.taskflow.taskflow.repository;

import com.taskflow.taskflow.model.CuponUsuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CuponUsuarioRepository extends JpaRepository<CuponUsuario, Long> {

    List<CuponUsuario> findByUsuarioId(Long usuarioId);

    boolean existsByUsuarioIdAndRecompensaId(Long usuarioId, Long recompensaId);
}