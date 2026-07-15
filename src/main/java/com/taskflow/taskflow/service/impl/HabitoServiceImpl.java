package com.taskflow.taskflow.service.impl;

import com.taskflow.taskflow.dto.HabitoDTO;
import com.taskflow.taskflow.model.Habito;
import com.taskflow.taskflow.model.SeguimientoHabito;
import com.taskflow.taskflow.model.Usuario;
import com.taskflow.taskflow.repository.HabitoRepository;
import com.taskflow.taskflow.repository.SeguimientoHabitoRepository;
import com.taskflow.taskflow.repository.UsuarioRepository;
import com.taskflow.taskflow.service.HabitoService;
import com.taskflow.taskflow.service.UsuarioService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class HabitoServiceImpl implements HabitoService {

    private final HabitoRepository habitoRepository;
    private final SeguimientoHabitoRepository seguimientoHabitoRepository;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;

    public HabitoServiceImpl(HabitoRepository habitoRepository,
            SeguimientoHabitoRepository seguimientoHabitoRepository,
            UsuarioRepository usuarioRepository,
            UsuarioService usuarioService) {
        this.habitoRepository = habitoRepository;
        this.seguimientoHabitoRepository = seguimientoHabitoRepository;
        this.usuarioRepository = usuarioRepository;
        this.usuarioService = usuarioService;
    }

    @Override
    public List<Habito> obtenerHabitosDisponibles(Long usuarioId) {
        return habitoRepository.findByUsuarioIdIsNullOrUsuarioId(usuarioId);
    }

    @Override
    @Transactional
    public Habito crearHabitoPersonalizado(HabitoDTO dto, Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Habito habito = new Habito();
        habito.setNombre(dto.getNombre());
        habito.setDescripcion(dto.getDescripcion());
        habito.setUsuario(usuario);

        return habitoRepository.save(habito);
    }

    @Override
    @Transactional
    public boolean marcarHabitoComoCompletadoHoy(Long habitoId, Long usuarioId) {
        LocalDate hoy = LocalDate.now();
        boolean yaCompletado = seguimientoHabitoRepository.existsByUsuarioIdAndHabitoIdAndFechaCompletado(usuarioId,
                habitoId, hoy);

        if (yaCompletado) {
            return false;
        }

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        Habito habito = habitoRepository.findById(habitoId)
                .orElseThrow(() -> new RuntimeException("Hábito no encontrado"));

        SeguimientoHabito seguimiento = new SeguimientoHabito();
        seguimiento.setFechaCompletado(hoy);
        seguimiento.setHabito(habito);
        seguimiento.setUsuario(usuario);

        seguimientoHabitoRepository.save(seguimiento);

        // Recompensa de 5 puntos por cada hábito cumplido
        usuarioService.sumarPuntos(usuarioId, 5);

        return true;
    }

    @Override
    public boolean estaCompletadoHoy(Long habitoId, Long usuarioId, LocalDate fecha) {
        return seguimientoHabitoRepository.existsByUsuarioIdAndHabitoIdAndFechaCompletado(usuarioId, habitoId, fecha);
    }
}