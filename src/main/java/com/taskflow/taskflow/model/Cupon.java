package com.taskflow.taskflow.model;

import jakarta.persistence.*;

@Entity
@Table(name = "cupones")
public class Cupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;
    private String descripcion;
    private int diasRachaRequeridos; // Ej: 3, 7, 15 días
    private String codigoDescuento; // El código que se revela al canjearlo

    // Constructor vacío
    public Cupon() {
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getDiasRachaRequeridos() {
        return diasRachaRequeridos;
    }

    public void setDiasRachaRequeridos(int diasRachaRequeridos) {
        this.diasRachaRequeridos = diasRachaRequeridos;
    }

    public String getCodigoDescuento() {
        return codigoDescuento;
    }

    public void setCodigoDescuento(String codigoDescuento) {
        this.codigoDescuento = codigoDescuento;
    }
}