package com.capimovil.app.notificaciones.service;


import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;

import com.capimovil.app.notificaciones.domain.NotificacionDocumento;
import com.capimovil.app.notificaciones.dto.NotificacionRequest;
import com.capimovil.app.notificaciones.dto.NotificacionResponse;
import com.capimovil.app.notificaciones.repository.NotificacionRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NotificacionService {

    private final NotificacionRepository notificacionRepository;

    public NotificacionResponse registrar(NotificacionRequest request) {
        NotificacionDocumento notificacion = NotificacionDocumento.builder()
                .idUsuario(request.idUsuario())
                .idEstudiante(limpiarTexto(request.idEstudiante()))
                .idRecorrido(limpiarTexto(request.idRecorrido()))
                .codigoNotificacion(generarCodigoSiNoExiste(request.codigoNotificacion()))
                .titulo(request.titulo().trim())
                .mensaje(request.mensaje().trim())
                .tipoNotificacion(request.tipoNotificacion().trim().toUpperCase())
                .canal(request.canal() != null && !request.canal().isBlank()
                        ? request.canal().trim().toUpperCase()
                        : "SISTEMA")
                .leido(false)
                .fechaEnvio(Instant.now())
                .estado(true)
                .build();

        return toResponse(notificacionRepository.save(notificacion));
    }

    public List<NotificacionResponse> listar() {
        return notificacionRepository.findByEstadoTrueOrderByFechaEnvioDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<NotificacionResponse> listarPorUsuario(String idUsuario) {
        return notificacionRepository.findByIdUsuarioAndEstadoTrueOrderByFechaEnvioDesc(idUsuario)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<NotificacionResponse> listarNoLeidasPorUsuario(String idUsuario) {
        return notificacionRepository.findByIdUsuarioAndLeidoFalseAndEstadoTrueOrderByFechaEnvioDesc(idUsuario)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public long contarNoLeidasPorUsuario(String idUsuario) {
        return notificacionRepository.countByIdUsuarioAndLeidoFalseAndEstadoTrue(idUsuario);
    }

    public NotificacionResponse marcarComoLeida(String id) {
        NotificacionDocumento notificacion = notificacionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Notificación no encontrada"));

        if (!Boolean.TRUE.equals(notificacion.getLeido())) {
            notificacion.setLeido(true);
            notificacion.setFechaLectura(Instant.now());
        }

        return toResponse(notificacionRepository.save(notificacion));
    }

    private NotificacionResponse toResponse(NotificacionDocumento n) {
        return new NotificacionResponse(
                n.getId(),
                n.getIdUsuario(),
                n.getIdEstudiante(),
                n.getIdRecorrido(),
                n.getCodigoNotificacion(),
                n.getTitulo(),
                n.getMensaje(),
                n.getTipoNotificacion(),
                n.getCanal(),
                n.getLeido(),
                n.getFechaLectura(),
                n.getFechaEnvio(),
                n.getEstado()
        );
    }

    private String generarCodigoSiNoExiste(String codigo) {
        if (codigo != null && !codigo.isBlank()) {
            return codigo.trim();
        }

        return "MNOT-" + System.currentTimeMillis();
    }

    private String limpiarTexto(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }

        return texto.trim();
    }
}
