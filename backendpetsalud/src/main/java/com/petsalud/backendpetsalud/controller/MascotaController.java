package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.service.MascotaService;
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
@RequestMapping("/api/mascotas")
@Tag(name = "Mascotas", description = "Gestión de mascotas y sus propietarios")
public class MascotaController {

    @Autowired
    private MascotaService mascotaService;

    @PostMapping("/propietario/{propietarioId}")
    @Operation(summary = "Registrar una mascota", description = "Registra una mascota asociada a un propietario.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Mascota registrada correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "500", description = "No fue posible registrar la mascota")
    })
    public ResponseEntity<EntityModel<Mascota>> registrarMascota(
            @Parameter(description = "Identificador del propietario", example = "1") @PathVariable Long propietarioId,
            @RequestBody Mascota mascota) {
        Mascota nuevaMascota = mascotaService.registrarMascota(mascota, propietarioId);
        return ResponseEntity.ok(toModel(nuevaMascota));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una mascota", description = "Busca una mascota por su identificador.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Mascota encontrada"),
            @ApiResponse(responseCode = "404", description = "No existe una mascota con ese identificador")
    })
    public ResponseEntity<EntityModel<Mascota>> obtenerMascotaPorId(@PathVariable Long id) {
        return mascotaService.obtenerMascotaPorId(id)
                .map(this::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar una mascota", description = "Actualiza la información de una mascota.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Mascota actualizada correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "500", description = "No fue posible actualizar la mascota")
    })
    public ResponseEntity<EntityModel<Mascota>> actualizarMascota(@PathVariable Long id, @RequestBody Mascota mascota) {
        Mascota mascotaActualizada = mascotaService.actualizarMascota(id, mascota);
        return ResponseEntity.ok(toModel(mascotaActualizada));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una mascota", description = "Elimina la mascota indicada.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Mascota eliminada correctamente")
    })
    public ResponseEntity<Void> eliminarMascota(@PathVariable Long id) {
        mascotaService.eliminarMascota(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/propietario/{propietarioId}")
    @Operation(summary = "Listar mascotas de un propietario", description = "Obtiene todas las mascotas asociadas a un propietario.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Mascotas del propietario obtenidas correctamente")
    })
    public ResponseEntity<CollectionModel<EntityModel<Mascota>>> listarMascotasPorPropietario(
            @PathVariable Long propietarioId) {
        List<Mascota> mascotas = mascotaService.listarMascotasPorPropietario(propietarioId);
        Link selfLink = linkTo(methodOn(MascotaController.class)
                .listarMascotasPorPropietario(propietarioId)).withSelfRel();
        return ResponseEntity.ok(toCollectionModel(mascotas, selfLink));
    }

    private EntityModel<Mascota> toModel(Mascota mascota) {
        EntityModel<Mascota> model = EntityModel.of(mascota);
        model.add(linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(mascota.getId())).withSelfRel());
        model.add(linkTo(methodOn(MascotaController.class)
                .actualizarMascota(mascota.getId(), null)).withRel("actualizar"));
        model.add(linkTo(methodOn(MascotaController.class)
                .eliminarMascota(mascota.getId())).withRel("eliminar"));

        if (mascota.getPropietario() != null && mascota.getPropietario().getId() != null) {
            Long propietarioId = mascota.getPropietario().getId();
            model.add(linkTo(methodOn(UsuarioController.class)
                    .obtenerUsuarioPorId(propietarioId)).withRel("propietario"));
            model.add(linkTo(methodOn(MascotaController.class)
                    .listarMascotasPorPropietario(propietarioId)).withRel("mascotas-del-propietario"));
        }

        model.add(linkTo(methodOn(CitaController.class)
                .listarCitasPorMascota(mascota.getId())).withRel("citas"));
        model.add(linkTo(methodOn(ExpedienteMedicoController.class)
                .listarRegistrosPorMascota(mascota.getId())).withRel("expedientes"));
        return model;
    }

    private CollectionModel<EntityModel<Mascota>> toCollectionModel(List<Mascota> mascotas, Link selfLink) {
        return CollectionModel.of(mascotas.stream().map(this::toModel).toList(), selfLink);
    }
}
