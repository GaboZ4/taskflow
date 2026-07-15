package com.taskflow.taskflow.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "seguimiento_habito", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "usuario_id", "habito_id", "fecha_completado" })
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SeguimientoHabito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fecha_completado", nullable = false)
    private LocalDate fechaCompletado = LocalDate.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "habito_id", nullable = false)
    private Habito habito;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;
}