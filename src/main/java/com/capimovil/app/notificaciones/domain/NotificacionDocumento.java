package com.capimovil.app.notificaciones.domain;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "notificaciones")
public class NotificacionDocumento {

    @Id
    private String id;

    private String idUsuario;
    private String idEstudiante;
    private String idRecorrido;

    private String codigoNotificacion;
    private String titulo;
    private String mensaje;
    private String tipoNotificacion;
    private String canal;

    private Boolean leido;
    private Instant fechaLectura;
    private Instant fechaEnvio;

    private Boolean estado;
}