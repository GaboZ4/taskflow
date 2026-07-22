package com.taskflow.taskflow.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "usuario")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, length = 20)
    private String rol = "ROLE_USER";

    @Column(name = "racha_actual")
    private Integer rachaActual = 0;

    @Column(name = "racha_maxima")
    private Integer rachaMaxima = 0;

    private Integer puntos = 0;

    // --- CAMPOS NUEVOS PARA LÓGICA DIARIA ---
    @Column(name = "puntos_hoy")
    private Integer puntosHoy = 0;

    @Column(name = "fecha_ultimos_puntos")
    private LocalDate fechaUltimosPuntos;

    @Column(name = "fecha_ultima_racha")
    private LocalDate fechaUltimaRacha;

    @Column(name = "escudos_racha")
    private Integer escudosRacha = 2;

    @Column(name = "fecha_registro", updatable = false)
    private LocalDateTime fechaRegistro = LocalDateTime.now();

    @Column(name = "intentos_fallidos")
    private Integer intentosFallidos = 0;

    @Column(name = "cuenta_bloqueada")
    private Boolean cuentaBloqueada = false;

    @Column(name = "tiempo_bloqueo")
    private LocalDateTime tiempoBloqueo;

    // Getters manuales protegidos contra valores NULL de la Base de Datos

    public int getIntentosFallidos() {
        return intentosFallidos != null ? intentosFallidos : 0;
    }

    public void setIntentosFallidos(Integer intentosFallidos) {
        this.intentosFallidos = intentosFallidos;
    }

    public boolean isCuentaBloqueada() {
        return Boolean.TRUE.equals(cuentaBloqueada);
    }

    public void setCuentaBloqueada(Boolean cuentaBloqueada) {
        this.cuentaBloqueada = cuentaBloqueada;
    }

    public LocalDateTime getTiempoBloqueo() {
        return tiempoBloqueo;
    }

    public void setTiempoBloqueo(LocalDateTime tiempoBloqueo) {
        this.tiempoBloqueo = tiempoBloqueo;
    }

    // Métodos auxiliares para evitar nulls en los campos nuevos
    public int getPuntosHoy() {
        return puntosHoy != null ? puntosHoy : 0;
    }

    public LocalDate getFechaUltimaRacha() {
        return fechaUltimaRacha;
    }

    public void setFechaUltimaRacha(LocalDate fechaUltimaRacha) {
        this.fechaUltimaRacha = fechaUltimaRacha;
    }

}