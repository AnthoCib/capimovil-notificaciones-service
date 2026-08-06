package com.capimovil.app.notificaciones.domain;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "notificaciones")
@CompoundIndexes({
        @CompoundIndex(name = "idx_usuario_fecha", def = "{'idUsuario': 1, 'fechaEnvio': -1}"),
        @CompoundIndex(name = "idx_estudiante_fecha", def = "{'idEstudiante': 1, 'fechaEnvio': -1}"),
        @CompoundIndex(name = "idx_recorrido_fecha", def = "{'idRecorrido': 1, 'fechaEnvio': -1}"),
        @CompoundIndex(name = "idx_usuario_leido_fecha", def = "{'idUsuario': 1, 'leido': 1, 'fechaEnvio': -1}")
})
public class NotificacionDocumento {

    @Id
    private String id;

    @Indexed(unique = true, sparse = true)
    private String eventId;

    @Indexed
    private String idUsuario;

    @Indexed
    private String idEstudiante;

    @Indexed
    private String idRecorrido;
 // Datos legibles guardados como snapshot de la notificación
    private String nombreEstudiante;
    private String nombreRuta;
    private String origen;
    private String destino;
    private String nombreParadero;
    private String direccionParadero;

    @Indexed(unique = true)
    private String codigoNotificacion;

    private String titulo;
    private String mensaje;
    private String tipoNotificacion;
    private String canal;

    @Indexed
    private Boolean leido;

    private Instant fechaLectura;

    @Indexed
    private Instant fechaEnvio;

    @Indexed
    private Boolean estado;
}
