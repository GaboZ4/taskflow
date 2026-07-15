package com.taskflow.taskflow.repository;

import com.taskflow.taskflow.model.Recompensa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecompensaRepository extends JpaRepository<Recompensa, Long> {

    List<Recompensa> findByRachaRequeridaLessThanEqual(Integer rachaActual);
}