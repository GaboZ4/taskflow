package com.taskflow.taskflow.model;

import jakarta.persistence.*;

@Entity
@Table(name = "usuario_cupones")
public class UsuarioCupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "cupon_id")
    private Cupon cupon;

    private boolean canjeado = true; // Si ya lo desbloqueó/reclamó

    public UsuarioCupon() {
    }

    public UsuarioCupon(Usuario usuario, Cupon cupon) {
        this.usuario = usuario;
        this.cupon = cupon;
        this.canjeado = true;
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Cupon getCupon() {
        return cupon;
    }

    public void setCupon(Cupon cupon) {
        this.cupon = cupon;
    }

    public boolean isCanjeado() {
        return canjeado;
    }

    public void setCanjeado(boolean canjeado) {
        this.canjeado = canjeado;
    }
}