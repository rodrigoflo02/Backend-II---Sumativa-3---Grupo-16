package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Recompensa;
import com.petsalud.backendpetsalud.service.RecompensaService;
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
@RequestMapping("/api/recompensas")
@Tag(name = "Recompensas", description = "Gestión de puntos y recompensas de clientes")
public class RecompensaController {

    @Autowired
    private RecompensaService recompensaService;

    @PostMapping("/usuario/{usuarioId}")
    @Operation(summary = "Registrar una recompensa", description = "Asocia una recompensa a un usuario.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Recompensa registrada correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "500", description = "No fue posible registrar la recompensa")
    })
    public ResponseEntity<EntityModel<Recompensa>> agregarRecompensa(
            @Parameter(description = "Identificador del usuario", example = "1") @PathVariable Long usuarioId,
            @RequestBody Recompensa recompensa) {
        Recompensa nuevaRecompensa = recompensaService.agregarRecompensa(usuarioId, recompensa);
        return ResponseEntity.ok(toModel(nuevaRecompensa));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una recompensa", description = "Busca una recompensa por su identificador.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Recompensa encontrada"),
            @ApiResponse(responseCode = "404", description = "No existe una recompensa con ese identificador")
    })
    public ResponseEntity<EntityModel<Recompensa>> obtenerRecompensaPorId(@PathVariable Long id) {
        return recompensaService.obtenerRecompensaPorId(id)
                .map(this::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/usuario/{usuarioId}")
    @Operation(summary = "Listar recompensas de un usuario", description = "Obtiene las recompensas asociadas a un usuario.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Recompensas del usuario obtenidas correctamente")
    })
    public ResponseEntity<CollectionModel<EntityModel<Recompensa>>> listarRecompensasPorUsuario(
            @PathVariable Long usuarioId) {
        List<Recompensa> recompensas = recompensaService.listarRecompensasPorUsuario(usuarioId);
        Link selfLink = linkTo(methodOn(RecompensaController.class)
                .listarRecompensasPorUsuario(usuarioId)).withSelfRel();
        return ResponseEntity.ok(toCollectionModel(recompensas, selfLink));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una recompensa", description = "Elimina la recompensa indicada.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Recompensa eliminada correctamente")
    })
    public ResponseEntity<Void> eliminarRecompensa(@PathVariable Long id) {
        recompensaService.eliminarRecompensa(id);
        return ResponseEntity.noContent().build();
    }

    private EntityModel<Recompensa> toModel(Recompensa recompensa) {
        EntityModel<Recompensa> model = EntityModel.of(recompensa);
        model.add(linkTo(methodOn(RecompensaController.class)
                .obtenerRecompensaPorId(recompensa.getId())).withSelfRel());
        model.add(linkTo(methodOn(RecompensaController.class)
                .eliminarRecompensa(recompensa.getId())).withRel("eliminar"));

        if (recompensa.getUsuario() != null && recompensa.getUsuario().getId() != null) {
            Long usuarioId = recompensa.getUsuario().getId();
            model.add(linkTo(methodOn(RecompensaController.class)
                    .listarRecompensasPorUsuario(usuarioId)).withRel("recompensas-del-usuario"));
            model.add(linkTo(methodOn(UsuarioController.class)
                    .obtenerUsuarioPorId(usuarioId)).withRel("usuario"));
        }

        return model;
    }

    private CollectionModel<EntityModel<Recompensa>> toCollectionModel(
            List<Recompensa> recompensas, Link selfLink) {
        return CollectionModel.of(recompensas.stream().map(this::toModel).toList(), selfLink);
    }
}
