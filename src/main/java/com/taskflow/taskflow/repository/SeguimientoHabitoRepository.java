package com.taskflow.taskflow.repository;

import com.taskflow.taskflow.model.SeguimientoHabito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SeguimientoHabitoRepository extends JpaRepository<SeguimientoHabito, Long> {

    List<SeguimientoHabito> findByUsuarioIdAndFechaCompletado(Long usuarioId, LocalDate fechaCompletado);

    Optional<SeguimientoHabito> findByUsuarioIdAndHabitoIdAndFechaCompletado(
            Long usuarioId, Long habitoId, LocalDate fechaCompletado);

    boolean existsByUsuarioIdAndHabitoIdAndFechaCompletado(
            Long usuarioId, Long habitoId, LocalDate fechaCompletado);
}