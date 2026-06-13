package com.capimovil.app.notificaciones.repository;


import com.capimovil.app.notificaciones.domain.NotificacionDocumento;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface NotificacionRepository extends MongoRepository<NotificacionDocumento, String> {

    List<NotificacionDocumento> findByEstadoTrueOrderByFechaEnvioDesc();

    List<NotificacionDocumento> findByIdUsuarioAndEstadoTrueOrderByFechaEnvioDesc(String idUsuario);

    List<NotificacionDocumento> findByIdUsuarioAndLeidoFalseAndEstadoTrueOrderByFechaEnvioDesc(String idUsuario);

    long countByIdUsuarioAndLeidoFalseAndEstadoTrue(String idUsuario);
}