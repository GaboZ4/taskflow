package com.taskflow.taskflow.repository;

import com.taskflow.taskflow.model.UsuarioCupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UsuarioCuponRepository extends JpaRepository<UsuarioCupon, Long> {
    List<UsuarioCupon> findByUsuarioId(Long usuarioId);

    boolean existsByUsuarioIdAndCuponId(Long usuarioId, Long cuponId);
}