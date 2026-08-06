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
            DateTimeFormatter.ofPattern(
                            "yyyyMMddHHmmssSSS",
                            Locale.ROOT
                    )
                    .withZone(ZoneOffset.UTC);

    private final NotificacionRepository notificacionRepository;

    public NotificacionResponse registrar(NotificacionRequest request) {

        String eventId = limpiarTexto(request.eventId());

        /*
         * Evita registrar dos veces una notificación proveniente
         * del mismo evento de otro microservicio.
         */
        if (eventId != null) {
            var existente =
                    notificacionRepository.findByEventIdAndEstadoTrue(eventId);

            if (existente.isPresent()) {
                log.info(
                        "Notificación idempotente ya registrada para eventId={}",
                        eventId
                );

                return toResponse(existente.get());
            }
        }

        String idUsuario = limpiarTextoObligatorio(
                request.idUsuario(),
                "El usuario destino es obligatorio"
        );

        String titulo = limpiarTextoObligatorio(
                request.titulo(),
                "El título es obligatorio"
        );

        String mensaje = limpiarTextoObligatorio(
                request.mensaje(),
                "El mensaje es obligatorio"
        );

        String tipoNotificacion = limpiarTextoObligatorio(
                request.tipoNotificacion(),
                "El tipo de notificación es obligatorio"
        ).toUpperCase(Locale.ROOT);

        String canal = limpiarTexto(request.canal());

        if (canal == null) {
            canal = "SISTEMA";
        } else {
            canal = canal.toUpperCase(Locale.ROOT);
        }

        NotificacionDocumento notificacion =
                NotificacionDocumento.builder()
                        .eventId(eventId)
                        .idUsuario(idUsuario)
                        .idEstudiante(limpiarTexto(request.idEstudiante()))
                        .idRecorrido(limpiarTexto(request.idRecorrido()))

                        /*
                         * Información legible que verá la aplicación móvil.
                         * Los UUID se conservan únicamente para las consultas
                         * internas y la navegación.
                         */
                        .nombreEstudiante(
                                limpiarTexto(request.nombreEstudiante())
                        )
                        .nombreRuta(
                                limpiarTexto(request.nombreRuta())
                        )
                        .origen(
                                limpiarTexto(request.origen())
                        )
                        .destino(
                                limpiarTexto(request.destino())
                        )
                        .nombreParadero(
                                limpiarTexto(request.nombreParadero())
                        )
                        .direccionParadero(
                                limpiarTexto(request.direccionParadero())
                        )

                        .codigoNotificacion(
                                generarCodigoSiNoExiste(
                                        request.codigoNotificacion()
                                )
                        )
                        .titulo(titulo)
                        .mensaje(mensaje)
                        .tipoNotificacion(tipoNotificacion)
                        .canal(canal)
                        .leido(false)
                        .fechaLectura(null)
                        .fechaEnvio(Instant.now())
                        .estado(true)
                        .build();

        NotificacionDocumento guardada =
                notificacionRepository.save(notificacion);

        log.info(
                "Notificación registrada id={} eventId={} usuario={} tipo={}",
                guardada.getId(),
                guardada.getEventId(),
                guardada.getIdUsuario(),
                guardada.getTipoNotificacion()
        );

        return toResponse(guardada);
    }

    public Page<NotificacionResponse> listar(Pageable pageable) {
        return notificacionRepository
                .findByEstadoTrue(pageable)
                .map(this::toResponse);
    }

    public Page<NotificacionResponse> listarPorUsuario(
            String idUsuario,
            Pageable pageable
    ) {
        String usuario = limpiarTextoObligatorio(
                idUsuario,
                "El identificador del usuario es obligatorio"
        );

        return notificacionRepository
                .findByIdUsuarioAndEstadoTrue(usuario, pageable)
                .map(this::toResponse);
    }

    public Page<NotificacionResponse> listarNoLeidasPorUsuario(
            String idUsuario,
            Pageable pageable
    ) {
        String usuario = limpiarTextoObligatorio(
                idUsuario,
                "El identificador del usuario es obligatorio"
        );

        return notificacionRepository
                .findByIdUsuarioAndLeidoFalseAndEstadoTrue(
                        usuario,
                        pageable
                )
                .map(this::toResponse);
    }

    public Page<NotificacionResponse> listarPorEstudiante(
            String idEstudiante,
            Pageable pageable
    ) {
        String estudiante = limpiarTextoObligatorio(
                idEstudiante,
                "El identificador del estudiante es obligatorio"
        );

        return notificacionRepository
                .findByIdEstudianteAndEstadoTrue(
                        estudiante,
                        pageable
                )
                .map(this::toResponse);
    }

    public Page<NotificacionResponse> listarPorRecorrido(
            String idRecorrido,
            Pageable pageable
    ) {
        String recorrido = limpiarTextoObligatorio(
                idRecorrido,
                "El identificador del recorrido es obligatorio"
        );

        return notificacionRepository
                .findByIdRecorridoAndEstadoTrue(
                        recorrido,
                        pageable
                )
                .map(this::toResponse);
    }

    public long contarNoLeidasPorUsuario(String idUsuario) {
        String usuario = limpiarTextoObligatorio(
                idUsuario,
                "El identificador del usuario es obligatorio"
        );

        return notificacionRepository
                .countByIdUsuarioAndLeidoFalseAndEstadoTrue(usuario);
    }

    public NotificacionResponse marcarComoLeida(String id) {

        String idNotificacion = limpiarTextoObligatorio(
                id,
                "El identificador de la notificación es obligatorio"
        );

        NotificacionDocumento notificacion =
                notificacionRepository.findById(idNotificacion)
                        .filter(n -> Boolean.TRUE.equals(n.getEstado()))
                        .orElseThrow(
                                () -> new IllegalArgumentException(
                                        "Notificación no encontrada"
                                )
                        );

        if (!Boolean.TRUE.equals(notificacion.getLeido())) {
            notificacion.setLeido(true);
            notificacion.setFechaLectura(Instant.now());

            notificacion =
                    notificacionRepository.save(notificacion);
        }

        return toResponse(notificacion);
    }

    public MarcarLeidasResponse marcarTodasComoLeidas(
            String idUsuario
    ) {
        String usuario = limpiarTextoObligatorio(
                idUsuario,
                "El identificador del usuario es obligatorio"
        );

        List<NotificacionDocumento> noLeidas =
                notificacionRepository
                        .findByIdUsuarioAndLeidoFalseAndEstadoTrue(
                                usuario
                        );

        Instant fechaLectura = Instant.now();

        noLeidas.forEach(notificacion -> {
            notificacion.setLeido(true);
            notificacion.setFechaLectura(fechaLectura);
        });

        if (!noLeidas.isEmpty()) {
            notificacionRepository.saveAll(noLeidas);
        }

        log.info(
                "Se marcaron {} notificaciones como leídas para usuario={}",
                noLeidas.size(),
                usuario
        );

        return new MarcarLeidasResponse(
                usuario,
                noLeidas.size()
        );
    }

    private NotificacionResponse toResponse(
            NotificacionDocumento notificacion
    ) {
        return new NotificacionResponse(
                notificacion.getId(),
                notificacion.getEventId(),
                notificacion.getIdUsuario(),
                notificacion.getIdEstudiante(),
                notificacion.getIdRecorrido(),

                notificacion.getNombreEstudiante(),
                notificacion.getNombreRuta(),
                notificacion.getOrigen(),
                notificacion.getDestino(),
                notificacion.getNombreParadero(),
                notificacion.getDireccionParadero(),

                notificacion.getCodigoNotificacion(),
                notificacion.getTitulo(),
                notificacion.getMensaje(),
                notificacion.getTipoNotificacion(),
                notificacion.getCanal(),
                notificacion.getLeido(),
                notificacion.getFechaLectura(),
                notificacion.getFechaEnvio(),
                notificacion.getEstado()
        );
    }

    private String generarCodigoSiNoExiste(String codigo) {

        String codigoLimpio = limpiarTexto(codigo);

        if (codigoLimpio != null) {
            return codigoLimpio;
        }

        String codigoGenerado;

        do {
            codigoGenerado =
                    "MNOT-"
                            + CODIGO_FORMATTER.format(Instant.now())
                            + "-"
                            + UUID.randomUUID()
                            .toString()
                            .substring(0, 8)
                            .toUpperCase(Locale.ROOT);

        } while (
                notificacionRepository.existsByCodigoNotificacion(
                        codigoGenerado
                )
        );

        return codigoGenerado;
    }

    private String limpiarTexto(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }

        return texto.trim();
    }

    private String limpiarTextoObligatorio(
            String texto,
            String mensaje
    ) {
        String textoLimpio = limpiarTexto(texto);

        if (textoLimpio == null) {
            throw new IllegalArgumentException(mensaje);
        }

        return textoLimpio;
    }
}