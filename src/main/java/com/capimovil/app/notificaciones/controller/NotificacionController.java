package com.capimovil.app.notificaciones.controller;



import com.capimovil.app.notificaciones.dto.NotificacionRequest;
import com.capimovil.app.notificaciones.dto.NotificacionResponse;
import com.capimovil.app.notificaciones.service.NotificacionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/mongo/notificaciones")
@RequiredArgsConstructor
public class NotificacionController {

    private final NotificacionService notificacionService;

    @PostMapping
    public NotificacionResponse registrar(@Valid @RequestBody NotificacionRequest request) {
        return notificacionService.registrar(request);
    }

    @GetMapping
    public List<NotificacionResponse> listar() {
        return notificacionService.listar();
    }

    @GetMapping("/usuario/{idUsuario}")
    public List<NotificacionResponse> listarPorUsuario(@PathVariable String idUsuario) {
        return notificacionService.listarPorUsuario(idUsuario);
    }

    @GetMapping("/usuario/{idUsuario}/no-leidas")
    public List<NotificacionResponse> listarNoLeidasPorUsuario(@PathVariable String idUsuario) {
        return notificacionService.listarNoLeidasPorUsuario(idUsuario);
    }

    @GetMapping("/usuario/{idUsuario}/no-leidas/count")
    public Map<String, Object> contarNoLeidas(@PathVariable String idUsuario) {
        return Map.of(
                "idUsuario", idUsuario,
                "noLeidas", notificacionService.contarNoLeidasPorUsuario(idUsuario)
        );
    }

    @PutMapping("/{id}/leer")
    public NotificacionResponse marcarComoLeida(@PathVariable String id) {
        return notificacionService.marcarComoLeida(id);
    }
}