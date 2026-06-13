package com.capimovil.app.notificaciones.dto;



import jakarta.validation.constraints.NotBlank;

public record NotificacionRequest(

        @NotBlank(message = "El usuario destino es obligatorio")
        String idUsuario,

        String idEstudiante,

        String idRecorrido,

        String codigoNotificacion,

        @NotBlank(message = "El título es obligatorio")
        String titulo,

        @NotBlank(message = "El mensaje es obligatorio")
        String mensaje,

        @NotBlank(message = "El tipo de notificación es obligatorio")
        String tipoNotificacion,

        String canal
) {
}