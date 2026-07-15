package com.taskflow.taskflow.service.impl;

import com.taskflow.taskflow.model.CuponUsuario;
import com.taskflow.taskflow.model.Recompensa;
import com.taskflow.taskflow.model.Usuario;
import com.taskflow.taskflow.repository.CuponUsuarioRepository;
import com.taskflow.taskflow.repository.RecompensaRepository;
import com.taskflow.taskflow.repository.UsuarioRepository;
import com.taskflow.taskflow.service.MascotaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MascotaServiceImpl implements MascotaService {

    private final UsuarioRepository usuarioRepository;
    private final RecompensaRepository recompensaRepository;
    private final CuponUsuarioRepository cuponUsuarioRepository;

    public MascotaServiceImpl(UsuarioRepository usuarioRepository,
            RecompensaRepository recompensaRepository,
            CuponUsuarioRepository cuponUsuarioRepository) {
        this.usuarioRepository = usuarioRepository;
        this.recompensaRepository = recompensaRepository;
        this.cuponUsuarioRepository = cuponUsuarioRepository;
    }

    @Override
    public String obtenerEstadoMascota(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (usuario.getRachaActual() == 0) {
            return "TRISTE";
        } else if (usuario.getRachaActual() >= 7) {
            return "EUPHORIC";
        } else {
            return "FELIZ";
        }
    }

    @Override
    public List<Recompensa> obtenerCatalogoPremios() {
        return recompensaRepository.findAll();
    }

    @Override
    public List<CuponUsuario> obtenerCuponesDelUsuario(Long usuarioId) {
        return cuponUsuarioRepository.findByUsuarioId(usuarioId);
    }

    @Override
    @Transactional
    public CuponUsuario canjearPremio(Long recompensaId, Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        Recompensa recompensa = recompensaRepository.findById(recompensaId)
                .orElseThrow(() -> new RuntimeException("Recompensa no encontrada"));

        if (usuario.getRachaActual() < recompensa.getRachaRequerida()) {
            throw new RuntimeException("No cumples con el nivel de racha necesario para canjear este premio.");
        }

        if (cuponUsuarioRepository.existsByUsuarioIdAndRecompensaId(usuarioId, recompensaId)) {
            throw new RuntimeException("Ya has reclamado esta recompensa anteriormente.");
        }

        CuponUsuario cupon = new CuponUsuario();
        cupon.setEstado("DISPONIBLE");
        cupon.setRecompensa(recompensa);
        cupon.setUsuario(usuario);

        return cuponUsuarioRepository.save(cupon);
    }
}