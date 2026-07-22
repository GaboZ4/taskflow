package com.taskflow.taskflow.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TareaDTO {

    private Long id;
    private String titulo;
    private String descripcion;

    // Esta anotación es clave para que el formulario pueda convertir el texto del
    // input
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime fechaVencimiento;

    private String prioridad; // ALTA, MEDIA, BAJA
    private Long categoriaId;
}