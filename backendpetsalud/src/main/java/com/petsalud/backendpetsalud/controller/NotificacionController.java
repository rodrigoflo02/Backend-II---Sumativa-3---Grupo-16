package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Notificacion;
import com.petsalud.backendpetsalud.service.NotificacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/notificaciones")
@Tag(name = "Notificaciones", description = "Notificaciones dirigidas a usuarios")
public class NotificacionController {

    @Autowired
    private NotificacionService notificacionService;

    @PostMapping("/usuario/{usuarioId}")
    @Operation(summary = "Enviar una notificación", description = "Crea una notificación para un usuario.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Notificación creada correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "500", description = "No fue posible crear la notificación")
    })
    public ResponseEntity<EntityModel<Notificacion>> enviarNotificacion(
            @Parameter(description = "Identificador del usuario destinatario", example = "1") @PathVariable Long usuarioId,
            @RequestBody Notificacion notificacion) {
        Notificacion nuevaNotificacion = notificacionService.enviarNotificacion(usuarioId, notificacion);
        return ResponseEntity.ok(toModel(nuevaNotificacion));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una notificación", description = "Busca una notificación por su identificador.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Notificación encontrada"),
            @ApiResponse(responseCode = "404", description = "No existe una notificación con ese identificador")
    })
    public ResponseEntity<EntityModel<Notificacion>> obtenerNotificacionPorId(@PathVariable Long id) {
        return notificacionService.obtenerNotificacionPorId(id)
                .map(this::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/usuario/{usuarioId}")
    @Operation(summary = "Listar notificaciones de un usuario", description = "Obtiene todas las notificaciones de un usuario.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Notificaciones obtenidas correctamente")
    })
    public ResponseEntity<CollectionModel<EntityModel<Notificacion>>> listarNotificacionesPorUsuario(
            @PathVariable Long usuarioId) {
        List<Notificacion> notificaciones = notificacionService.listarNotificacionesPorUsuario(usuarioId);
        Link selfLink = linkTo(methodOn(NotificacionController.class)
                .listarNotificacionesPorUsuario(usuarioId)).withSelfRel();
        return ResponseEntity.ok(toCollectionModel(notificaciones, selfLink));
    }

    @GetMapping("/usuario/{usuarioId}/no-leidas")
    @Operation(summary = "Listar notificaciones no leídas", description = "Obtiene las notificaciones pendientes de lectura de un usuario.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Notificaciones no leídas obtenidas correctamente")
    })
    public ResponseEntity<CollectionModel<EntityModel<Notificacion>>> listarNotificacionesNoLeidas(
            @PathVariable Long usuarioId) {
        List<Notificacion> notificaciones = notificacionService.listarNotificacionesNoLeidas(usuarioId);
        Link selfLink = linkTo(methodOn(NotificacionController.class)
                .listarNotificacionesNoLeidas(usuarioId)).withSelfRel();
        return ResponseEntity.ok(toCollectionModel(notificaciones, selfLink));
    }

    @PutMapping("/{id}/leida")
    @Operation(summary = "Marcar notificación como leída", description = "Actualiza el estado de lectura de la notificación indicada.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Notificación marcada como leída"),
            @ApiResponse(responseCode = "500", description = "No fue posible actualizar la notificación")
    })
    public ResponseEntity<Void> marcarComoLeida(@PathVariable Long id) {
        notificacionService.marcarComoLeida(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una notificación", description = "Elimina la notificación indicada.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Notificación eliminada correctamente")
    })
    public ResponseEntity<Void> eliminarNotificacion(@PathVariable Long id) {
        notificacionService.eliminarNotificacion(id);
        return ResponseEntity.noContent().build();
    }

    private EntityModel<Notificacion> toModel(Notificacion notificacion) {
        EntityModel<Notificacion> model = EntityModel.of(notificacion);
        model.add(linkTo(methodOn(NotificacionController.class)
                .obtenerNotificacionPorId(notificacion.getId())).withSelfRel());
        model.add(linkTo(methodOn(NotificacionController.class)
                .marcarComoLeida(notificacion.getId())).withRel("marcar-leida"));
        model.add(linkTo(methodOn(NotificacionController.class)
                .eliminarNotificacion(notificacion.getId())).withRel("eliminar"));

        if (notificacion.getUsuario() != null && notificacion.getUsuario().getId() != null) {
            Long usuarioId = notificacion.getUsuario().getId();
            model.add(linkTo(methodOn(NotificacionController.class)
                    .listarNotificacionesPorUsuario(usuarioId)).withRel("notificaciones-del-usuario"));
            model.add(linkTo(methodOn(UsuarioController.class)
                    .obtenerUsuarioPorId(usuarioId)).withRel("usuario"));
        }

        return model;
    }

    private CollectionModel<EntityModel<Notificacion>> toCollectionModel(
            List<Notificacion> notificaciones, Link selfLink) {
        return CollectionModel.of(notificaciones.stream().map(this::toModel).toList(), selfLink);
    }
}
