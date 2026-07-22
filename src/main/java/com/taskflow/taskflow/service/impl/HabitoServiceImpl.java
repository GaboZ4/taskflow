package com.taskflow.taskflow.service.impl;

import com.taskflow.taskflow.dto.HabitoDTO;
import com.taskflow.taskflow.model.Habito;
import com.taskflow.taskflow.model.SeguimientoHabito;
import com.taskflow.taskflow.model.Usuario;
import com.taskflow.taskflow.repository.HabitoRepository;
import com.taskflow.taskflow.repository.SeguimientoHabitoRepository;
import com.taskflow.taskflow.repository.UsuarioRepository;
import com.taskflow.taskflow.service.HabitoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class HabitoServiceImpl implements HabitoService {

    private final HabitoRepository habitoRepository;
    private final SeguimientoHabitoRepository seguimientoHabitoRepository;
    private final UsuarioRepository usuarioRepository;

    public HabitoServiceImpl(HabitoRepository habitoRepository,
            SeguimientoHabitoRepository seguimientoHabitoRepository,
            UsuarioRepository usuarioRepository) {
        this.habitoRepository = habitoRepository;
        this.seguimientoHabitoRepository = seguimientoHabitoRepository;
        this.usuarioRepository = usuarioRepository;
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
        LocalDate ayer = hoy.minusDays(1);

        boolean yaCompletado = seguimientoHabitoRepository.existsByUsuarioIdAndHabitoIdAndFechaCompletado(usuarioId,
                habitoId, hoy);

        if (yaCompletado) {
            return false;
        }

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        Habito habito = habitoRepository.findById(habitoId)
                .orElseThrow(() -> new RuntimeException("Hábito no encontrado"));

        // 1. Guardar el seguimiento
        SeguimientoHabito seguimiento = new SeguimientoHabito();
        seguimiento.setFechaCompletado(hoy);
        seguimiento.setHabito(habito);
        seguimiento.setUsuario(usuario);
        seguimientoHabitoRepository.save(seguimiento);

        // 2. Lógica de Racha
        if (usuario.getFechaUltimaRacha() == null || usuario.getFechaUltimaRacha().isBefore(ayer)) {
            // Si nunca ha tenido racha o la rompió (pasaron más de 24h), reinicia a 1
            usuario.setRachaActual(1);
        } else if (usuario.getFechaUltimaRacha().equals(ayer)) {
            // Si completó ayer, incrementa
            usuario.setRachaActual(usuario.getRachaActual() + 1);
        }

        // Actualizar racha máxima si superó la actual
        if (usuario.getRachaActual() > usuario.getRachaMaxima()) {
            usuario.setRachaMaxima(usuario.getRachaActual());
        }

        usuario.setFechaUltimaRacha(hoy);

        // 3. Lógica de Puntos
        if (usuario.getFechaUltimosPuntos() == null || !usuario.getFechaUltimosPuntos().equals(hoy)) {
            usuario.setPuntosHoy(0);
            usuario.setFechaUltimosPuntos(hoy);
        }

        if (usuario.getPuntosHoy() < 10) {
            int puntosAIncrementar = 5;
            if (usuario.getPuntosHoy() + puntosAIncrementar > 10) {
                puntosAIncrementar = 10 - usuario.getPuntosHoy();
            }
            usuario.setPuntos(usuario.getPuntos() + puntosAIncrementar);
            usuario.setPuntosHoy(usuario.getPuntosHoy() + puntosAIncrementar);
        }

        usuarioRepository.save(usuario);
        return true;
    }

    @Override
    public boolean estaCompletadoHoy(Long habitoId, Long usuarioId, LocalDate fecha) {
        return seguimientoHabitoRepository.existsByUsuarioIdAndHabitoIdAndFechaCompletado(usuarioId, habitoId, fecha);
    }
}