package com.capimovil.app.notificaciones.service;

import com.capimovil.app.notificaciones.domain.NotificacionDocumento;
import com.capimovil.app.notificaciones.dto.MarcarLeidasResponse;
import com.capimovil.app.notificaciones.dto.NotificacionRequest;
import com.capimovil.app.notificaciones.dto.NotificacionResponse;
import com.capimovil.app.notificaciones.repository.NotificacionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificacionService {

    private static final DateTimeFormatter CODIGO_FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS", Locale.ROOT)
                    .withZone(ZoneOffset.UTC);

    private final NotificacionRepository notificacionRepository;

    public NotificacionResponse registrar(NotificacionRequest request) {
        String eventId = limpiarTexto(request.eventId());

        if (eventId != null) {
            var existente = notificacionRepository.findByEventIdAndEstadoTrue(eventId);
            if (existente.isPresent()) {
                log.info("Notificacion idempotente ya registrada para eventId={}", eventId);
                return toResponse(existente.get());
            }
        }

        NotificacionDocumento notificacion = NotificacionDocumento.builder()
                .eventId(eventId)
                .idUsuario(limpiarTextoObligatorio(request.idUsuario(), "El usuario destino es obligatorio"))
                .idEstudiante(limpiarTexto(request.idEstudiante()))
                .idRecorrido(limpiarTexto(request.idRecorrido()))
                .codigoNotificacion(generarCodigoSiNoExiste(request.codigoNotificacion()))
                .titulo(limpiarTextoObligatorio(request.titulo(), "El titulo es obligatorio"))
                .mensaje(limpiarTextoObligatorio(request.mensaje(), "El mensaje es obligatorio"))
                .tipoNotificacion(limpiarTextoObligatorio(request.tipoNotificacion(), "El tipo de notificacion es obligatorio").toUpperCase(Locale.ROOT))
                .canal(limpiarTexto(request.canal()) != null
                        ? limpiarTexto(request.canal()).toUpperCase(Locale.ROOT)
                        : "SISTEMA")
                .leido(false)
                .fechaEnvio(Instant.now())
                .estado(true)
                .build();

        NotificacionDocumento guardada = notificacionRepository.save(notificacion);
        log.info("Notificacion registrada id={} eventId={} usuario={}",
                guardada.getId(),
                guardada.getEventId(),
                guardada.getIdUsuario());

        return toResponse(guardada);
    }

    public Page<NotificacionResponse> listar(Pageable pageable) {
        return notificacionRepository.findByEstadoTrue(pageable)
                .map(this::toResponse);
    }

    public Page<NotificacionResponse> listarPorUsuario(String idUsuario, Pageable pageable) {
        return notificacionRepository.findByIdUsuarioAndEstadoTrue(idUsuario, pageable)
                .map(this::toResponse);
    }

    public Page<NotificacionResponse> listarNoLeidasPorUsuario(String idUsuario, Pageable pageable) {
        return notificacionRepository.findByIdUsuarioAndLeidoFalseAndEstadoTrue(idUsuario, pageable)
                .map(this::toResponse);
    }

    public Page<NotificacionResponse> listarPorEstudiante(String idEstudiante, Pageable pageable) {
        return notificacionRepository.findByIdEstudianteAndEstadoTrue(idEstudiante, pageable)
                .map(this::toResponse);
    }

    public Page<NotificacionResponse> listarPorRecorrido(String idRecorrido, Pageable pageable) {
        return notificacionRepository.findByIdRecorridoAndEstadoTrue(idRecorrido, pageable)
                .map(this::toResponse);
    }

    public long contarNoLeidasPorUsuario(String idUsuario) {
        return notificacionRepository.countByIdUsuarioAndLeidoFalseAndEstadoTrue(idUsuario);
    }

    public NotificacionResponse marcarComoLeida(String id) {
        NotificacionDocumento notificacion = notificacionRepository.findById(id)
                .filter(n -> Boolean.TRUE.equals(n.getEstado()))
                .orElseThrow(() -> new IllegalArgumentException("Notificacion no encontrada"));

        if (!Boolean.TRUE.equals(notificacion.getLeido())) {
            notificacion.setLeido(true);
            notificacion.setFechaLectura(Instant.now());
            notificacion = notificacionRepository.save(notificacion);
        }

        return toResponse(notificacion);
    }

    public MarcarLeidasResponse marcarTodasComoLeidas(String idUsuario) {
        List<NotificacionDocumento> noLeidas =
                notificacionRepository.findByIdUsuarioAndLeidoFalseAndEstadoTrue(idUsuario);

        Instant ahora = Instant.now();
        noLeidas.forEach(n -> {
            n.setLeido(true);
            n.setFechaLectura(ahora);
        });

        if (!noLeidas.isEmpty()) {
            notificacionRepository.saveAll(noLeidas);
        }

        return new MarcarLeidasResponse(idUsuario, noLeidas.size());
    }

    private NotificacionResponse toResponse(NotificacionDocumento n) {
        return new NotificacionResponse(
                n.getId(),
                n.getEventId(),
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
        String codigoLimpio = limpiarTexto(codigo);
        if (codigoLimpio != null) {
            return codigoLimpio;
        }

        String generado;
        do {
            generado = "MNOT-" + CODIGO_FORMATTER.format(Instant.now())
                    + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        } while (notificacionRepository.existsByCodigoNotificacion(generado));

        return generado;
    }

    private String limpiarTexto(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }

        return texto.trim();
    }

    private String limpiarTextoObligatorio(String texto, String mensaje) {
        String limpio = limpiarTexto(texto);
        if (limpio == null) {
            throw new IllegalArgumentException(mensaje);
        }

        return limpio;
    }
}
