package com.taskflow.taskflow.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TareaDTO {

    private Long id;
    private String titulo;
    private String descripcion;
    private LocalDateTime fechaVencimiento;
    private String prioridad; // ALTA, MEDIA, BAJA
    private Long categoriaId;
}