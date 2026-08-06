package com.capimovil.app.notificaciones.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NotificacionRequest(

        @Size(max = 120, message = "El eventId no debe superar los 120 caracteres")
        String eventId,

        @NotBlank(message = "El usuario destino es obligatorio")
        @Size(max = 80, message = "El usuario destino no debe superar los 80 caracteres")
        String idUsuario,

        @Size(max = 80, message = "El estudiante no debe superar los 80 caracteres")
        String idEstudiante,

        @Size(max = 80, message = "El recorrido no debe superar los 80 caracteres")
        String idRecorrido,
        @Size(max = 160, message = "El nombre del estudiante no debe superar los 160 caracteres")
        String nombreEstudiante,

        @Size(max = 160, message = "El nombre de la ruta no debe superar los 160 caracteres")
        String nombreRuta,

        @Size(max = 250, message = "El origen no debe superar los 250 caracteres")
        String origen,

        @Size(max = 250, message = "El destino no debe superar los 250 caracteres")
        String destino,

        @Size(max = 160, message = "El nombre del paradero no debe superar los 160 caracteres")
        String nombreParadero,

        @Size(max = 250, message = "La direccion del paradero no debe superar los 250 caracteres")
        String direccionParadero,

        @Size(max = 60, message = "El codigo de notificacion no debe superar los 60 caracteres")
        String codigoNotificacion,

        @NotBlank(message = "El titulo es obligatorio")
        @Size(max = 150, message = "El titulo no debe superar los 150 caracteres")
        String titulo,

        @NotBlank(message = "El mensaje es obligatorio")
        @Size(max = 500, message = "El mensaje no debe superar los 500 caracteres")
        String mensaje,

        @NotBlank(message = "El tipo de notificacion es obligatorio")
        @Size(max = 50, message = "El tipo de notificacion no debe superar los 50 caracteres")
        String tipoNotificacion,

        @Size(max = 30, message = "El canal no debe superar los 30 caracteres")
        String canal
) {
}
