package com.taskflow.taskflow.service;

import com.taskflow.taskflow.model.Cupon;
import com.taskflow.taskflow.model.Usuario;
import com.taskflow.taskflow.model.UsuarioCupon;

import java.util.List;

public interface CuponService {
    List<Cupon> listarTodos();

    List<UsuarioCupon> obtenerCuponesDeUsuario(Long usuarioId);

    boolean reclamarCupon(Usuario usuario, Long cuponId);
}