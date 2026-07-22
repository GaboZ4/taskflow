package com.taskflow.taskflow.service.impl;

import com.taskflow.taskflow.model.Cupon;
import com.taskflow.taskflow.model.Usuario;
import com.taskflow.taskflow.model.UsuarioCupon;
import com.taskflow.taskflow.repository.CuponRepository;
import com.taskflow.taskflow.repository.UsuarioCuponRepository;
import com.taskflow.taskflow.service.CuponService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CuponServiceImpl implements CuponService {

    private final CuponRepository cuponRepository;
    private final UsuarioCuponRepository usuarioCuponRepository;

    public CuponServiceImpl(CuponRepository cuponRepository, UsuarioCuponRepository usuarioCuponRepository) {
        this.cuponRepository = cuponRepository;
        this.usuarioCuponRepository = usuarioCuponRepository;
    }

    @Override
    public List<Cupon> listarTodos() {
        return cuponRepository.findAll();
    }

    @Override
    public List<UsuarioCupon> obtenerCuponesDeUsuario(Long usuarioId) {
        return usuarioCuponRepository.findByUsuarioId(usuarioId);
    }

    @Override
    public boolean reclamarCupon(Usuario usuario, Long cuponId) {
        Cupon cupon = cuponRepository.findById(cuponId).orElse(null);
        if (cupon == null)
            return false;

        // Validar si el usuario ya lo reclamó antes
        boolean yaReclamado = usuarioCuponRepository.existsByUsuarioIdAndCuponId(usuario.getId(), cuponId);
        if (yaReclamado)
            return false;

        // Validar si la racha actual cumple con la requerida (sin reiniciar la racha)
        int rachaUsuario = usuario.getRachaActual();

        if (rachaUsuario >= cupon.getDiasRachaRequeridos()) {
            UsuarioCupon usuarioCupon = new UsuarioCupon(usuario, cupon);
            usuarioCuponRepository.save(usuarioCupon);
            return true;
        }

        return false;
    }
}