package com.taskflow.taskflow.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "cupon_usuario")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CuponUsuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fecha_desbloqueo", updatable = false)
    private LocalDateTime fechaDesbloqueo = LocalDateTime.now();

    @Column(nullable = false, length = 20)
    private String estado = "DISPONIBLE"; // DISPONIBLE, CANJEADO

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recompensa_id", nullable = false)
    private Recompensa recompensa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;
}