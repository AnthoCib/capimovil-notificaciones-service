package com.capimovil.app.notificaciones.repository;

import com.capimovil.app.notificaciones.domain.NotificacionDocumento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface NotificacionRepository extends MongoRepository<NotificacionDocumento, String> {

    Page<NotificacionDocumento> findByEstadoTrue(Pageable pageable);

    Page<NotificacionDocumento> findByIdUsuarioAndEstadoTrue(String idUsuario, Pageable pageable);

    Page<NotificacionDocumento> findByIdUsuarioAndLeidoFalseAndEstadoTrue(String idUsuario, Pageable pageable);

    Page<NotificacionDocumento> findByIdEstudianteAndEstadoTrue(String idEstudiante, Pageable pageable);

    Page<NotificacionDocumento> findByIdRecorridoAndEstadoTrue(String idRecorrido, Pageable pageable);

    List<NotificacionDocumento> findByIdUsuarioAndLeidoFalseAndEstadoTrue(String idUsuario);

    long countByIdUsuarioAndLeidoFalseAndEstadoTrue(String idUsuario);

    Optional<NotificacionDocumento> findByEventIdAndEstadoTrue(String eventId);

    boolean existsByCodigoNotificacion(String codigoNotificacion);
}
