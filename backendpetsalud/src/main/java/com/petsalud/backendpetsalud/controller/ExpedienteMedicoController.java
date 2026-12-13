package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.service.ExpedienteMedicoService;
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
@RequestMapping("/api/expedientes")
@Tag(name = "Expedientes médicos", description = "Gestión de expedientes clínicos de mascotas")
public class ExpedienteMedicoController {

    @Autowired
    private ExpedienteMedicoService expedienteMedicoService;

    @PostMapping
    @Operation(summary = "Crear un expediente médico", description = "Registra información clínica para una mascota y un veterinario.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Expediente registrado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "500", description = "No fue posible registrar el expediente")
    })
    public ResponseEntity<EntityModel<ExpedienteMedico>> agregarRegistro(
            @Parameter(description = "Identificador de la mascota", example = "1") @RequestParam Long mascotaId,
            @Parameter(description = "Identificador del veterinario", example = "2") @RequestParam Long veterinarioId,
            @RequestBody ExpedienteMedico registro) {
        ExpedienteMedico nuevoRegistro = expedienteMedicoService.agregarRegistro(mascotaId, veterinarioId, registro);
        return ResponseEntity.ok(toModel(nuevoRegistro));
    }

    @GetMapping
    @Operation(summary = "Listar expedientes médicos", description = "Obtiene todos los expedientes médicos registrados.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de expedientes obtenida correctamente")
    })
    public ResponseEntity<CollectionModel<EntityModel<ExpedienteMedico>>> listarTodosLosRegistros() {
        List<ExpedienteMedico> registros = expedienteMedicoService.listarTodosLosRegistros();
        Link selfLink = linkTo(methodOn(ExpedienteMedicoController.class).listarTodosLosRegistros()).withSelfRel();
        return ResponseEntity.ok(toCollectionModel(registros, selfLink));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un expediente médico", description = "Busca un expediente por su identificador.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Expediente encontrado"),
            @ApiResponse(responseCode = "404", description = "No existe un expediente con ese identificador")
    })
    public ResponseEntity<EntityModel<ExpedienteMedico>> obtenerRegistroPorId(@PathVariable Long id) {
        return expedienteMedicoService.obtenerRegistroPorId(id)
                .map(this::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/mascota/{mascotaId}")
    @Operation(summary = "Listar expedientes de una mascota", description = "Obtiene los expedientes asociados a una mascota.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Expedientes de la mascota obtenidos correctamente")
    })
    public ResponseEntity<CollectionModel<EntityModel<ExpedienteMedico>>> listarRegistrosPorMascota(@PathVariable Long mascotaId) {
        List<ExpedienteMedico> registros = expedienteMedicoService.listarRegistrosPorMascota(mascotaId);
        Link selfLink = linkTo(methodOn(ExpedienteMedicoController.class)
                .listarRegistrosPorMascota(mascotaId)).withSelfRel();
        return ResponseEntity.ok(toCollectionModel(registros, selfLink));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un expediente médico", description = "Elimina el expediente indicado.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Expediente eliminado correctamente")
    })
    public ResponseEntity<Void> eliminarRegistro(@PathVariable Long id) {
        expedienteMedicoService.eliminarRegistro(id);
        return ResponseEntity.noContent().build();
    }

    private EntityModel<ExpedienteMedico> toModel(ExpedienteMedico registro) {
        EntityModel<ExpedienteMedico> model = EntityModel.of(registro);
        model.add(linkTo(methodOn(ExpedienteMedicoController.class)
                .obtenerRegistroPorId(registro.getId())).withSelfRel());
        model.add(linkTo(methodOn(ExpedienteMedicoController.class)
                .listarTodosLosRegistros()).withRel("expedientes"));
        model.add(linkTo(methodOn(ExpedienteMedicoController.class)
                .eliminarRegistro(registro.getId())).withRel("eliminar"));

        if (registro.getMascota() != null && registro.getMascota().getId() != null) {
            model.add(linkTo(methodOn(MascotaController.class)
                    .obtenerMascotaPorId(registro.getMascota().getId())).withRel("mascota"));
        }

        if (registro.getVeterinario() != null && registro.getVeterinario().getId() != null) {
            model.add(linkTo(methodOn(UsuarioController.class)
                    .obtenerUsuarioPorId(registro.getVeterinario().getId())).withRel("veterinario"));
        }

        return model;
    }

    private CollectionModel<EntityModel<ExpedienteMedico>> toCollectionModel(
            List<ExpedienteMedico> registros, Link selfLink) {
        return CollectionModel.of(registros.stream().map(this::toModel).toList(), selfLink);
    }
}
