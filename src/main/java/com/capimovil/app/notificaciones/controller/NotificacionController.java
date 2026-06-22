package com.capimovil.app.notificaciones.controller;

import com.capimovil.app.notificaciones.dto.MarcarLeidasResponse;
import com.capimovil.app.notificaciones.dto.NotificacionRequest;
import com.capimovil.app.notificaciones.dto.NotificacionResponse;
import com.capimovil.app.notificaciones.service.NotificacionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/mongo/notificaciones")
@RequiredArgsConstructor
public class NotificacionController {

    private final NotificacionService notificacionService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','SISTEMA')")
    public NotificacionResponse registrar(@Valid @RequestBody NotificacionRequest request) {
        return notificacionService.registrar(request);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public Page<NotificacionResponse> listar(
            @PageableDefault(size = 20, sort = "fechaEnvio", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return notificacionService.listar(pageable);
    }

    @GetMapping("/usuario/{idUsuario}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','PADRE','PADRE_FAMILIA','CONDUCTOR','SISTEMA')")
    public Page<NotificacionResponse> listarPorUsuario(
            @PathVariable String idUsuario,
            @PageableDefault(size = 20, sort = "fechaEnvio", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return notificacionService.listarPorUsuario(idUsuario, pageable);
    }

    @GetMapping("/usuario/{idUsuario}/no-leidas")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','PADRE','PADRE_FAMILIA','CONDUCTOR','SISTEMA')")
    public Page<NotificacionResponse> listarNoLeidasPorUsuario(
            @PathVariable String idUsuario,
            @PageableDefault(size = 20, sort = "fechaEnvio", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return notificacionService.listarNoLeidasPorUsuario(idUsuario, pageable);
    }

    @GetMapping("/usuario/{idUsuario}/no-leidas/count")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','PADRE','PADRE_FAMILIA','CONDUCTOR','SISTEMA')")
    public Map<String, Object> contarNoLeidas(@PathVariable String idUsuario) {
        return Map.of(
                "idUsuario", idUsuario,
                "noLeidas", notificacionService.contarNoLeidasPorUsuario(idUsuario)
        );
    }

    @GetMapping("/estudiante/{idEstudiante}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','PADRE','PADRE_FAMILIA','CONDUCTOR','SISTEMA')")
    public Page<NotificacionResponse> listarPorEstudiante(
            @PathVariable String idEstudiante,
            @PageableDefault(size = 20, sort = "fechaEnvio", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return notificacionService.listarPorEstudiante(idEstudiante, pageable);
    }

    @GetMapping("/recorrido/{idRecorrido}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','PADRE','PADRE_FAMILIA','CONDUCTOR','SISTEMA')")
    public Page<NotificacionResponse> listarPorRecorrido(
            @PathVariable String idRecorrido,
            @PageableDefault(size = 20, sort = "fechaEnvio", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return notificacionService.listarPorRecorrido(idRecorrido, pageable);
    }

    @PutMapping("/{id}/leer")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','PADRE','PADRE_FAMILIA','CONDUCTOR','SISTEMA')")
    public NotificacionResponse marcarComoLeida(@PathVariable String id) {
        return notificacionService.marcarComoLeida(id);
    }

    @PutMapping("/usuario/{idUsuario}/leer-todas")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','PADRE','PADRE_FAMILIA','CONDUCTOR','SISTEMA')")
    public MarcarLeidasResponse marcarTodasComoLeidas(@PathVariable String idUsuario) {
        return notificacionService.marcarTodasComoLeidas(idUsuario);
    }
}
