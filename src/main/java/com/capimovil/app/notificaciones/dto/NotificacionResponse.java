package com.capimovil.app.notificaciones.dto;

import java.time.Instant;

public record NotificacionResponse(
        String id,
        String eventId,
        String idUsuario,
        String idEstudiante,
        String idRecorrido,
        String codigoNotificacion,
        String titulo,
        String mensaje,
        String tipoNotificacion,
        String canal,
        Boolean leido,
        Instant fechaLectura,
        Instant fechaEnvio,
        Boolean estado
) {
}
