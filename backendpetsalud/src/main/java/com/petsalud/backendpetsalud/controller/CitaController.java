package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.service.CitaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/citas")
@Tag(name = "Citas", description = "Agendamiento y seguimiento de citas veterinarias")
public class CitaController {

    @Autowired
    private CitaService citaService;

    @PostMapping
    @Operation(summary = "Agendar una cita", description = "Agenda una cita para una mascota con un veterinario.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cita agendada correctamente"),
            @ApiResponse(responseCode = "400", description = "Parámetros inválidos"),
            @ApiResponse(responseCode = "500", description = "No fue posible agendar la cita")
    })
    public ResponseEntity<EntityModel<Cita>> agendarCita(
            @Parameter(description = "Identificador de la mascota", example = "1") @RequestParam Long mascotaId,
            @Parameter(description = "Identificador del veterinario", example = "2") @RequestParam Long veterinarioId,
            @Parameter(description = "Fecha y hora en formato ISO 8601", example = "2026-12-20T14:30:00")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam LocalDateTime fechaHora,
            @Parameter(description = "Motivo de la cita", example = "Control anual") @RequestParam String motivo) {
        Cita nuevaCita = citaService.agendarCita(mascotaId, veterinarioId, fechaHora, motivo);
        return ResponseEntity.ok(toModel(nuevaCita));
    }

    @GetMapping
    @Operation(summary = "Listar todas las citas", description = "Obtiene la lista completa de citas registradas.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de citas obtenida correctamente")
    })
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarTodasLasCitas() {
        List<Cita> citas = citaService.listarTodasLasCitas();
        Link selfLink = linkTo(methodOn(CitaController.class).listarTodasLasCitas()).withSelfRel();
        return ResponseEntity.ok(toCollectionModel(citas, selfLink));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una cita", description = "Busca una cita por su identificador.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cita encontrada"),
            @ApiResponse(responseCode = "404", description = "No existe una cita con ese identificador")
    })
    public ResponseEntity<EntityModel<Cita>> obtenerCitaPorId(@PathVariable Long id) {
        return citaService.obtenerCitaPorId(id)
                .map(this::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/estado")
    @Operation(summary = "Actualizar estado de una cita", description = "Modifica el estado de una cita existente.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Estado actualizado correctamente"),
            @ApiResponse(responseCode = "500", description = "No fue posible actualizar la cita")
    })
    public ResponseEntity<EntityModel<Cita>> actualizarEstadoCita(@PathVariable Long id, @RequestParam String estado) {
        Cita citaActualizada = citaService.actualizarEstadoCita(id, estado);
        return ResponseEntity.ok(toModel(citaActualizada));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancelar una cita", description = "Elimina la cita indicada.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Cita cancelada correctamente")
    })
    public ResponseEntity<Void> cancelarCita(@PathVariable Long id) {
        citaService.cancelarCita(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/mascota/{mascotaId}")
    @Operation(summary = "Listar citas de una mascota", description = "Obtiene las citas asociadas a una mascota.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Citas de la mascota obtenidas correctamente")
    })
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarCitasPorMascota(@PathVariable Long mascotaId) {
        List<Cita> citas = citaService.listarCitasPorMascota(mascotaId);
        Link selfLink = linkTo(methodOn(CitaController.class).listarCitasPorMascota(mascotaId)).withSelfRel();
        return ResponseEntity.ok(toCollectionModel(citas, selfLink));
    }

    @GetMapping("/veterinario/{veterinarioId}")
    @Operation(summary = "Listar citas de un veterinario", description = "Obtiene las citas asignadas a un veterinario.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Citas del veterinario obtenidas correctamente")
    })
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarCitasPorVeterinario(@PathVariable Long veterinarioId) {
        List<Cita> citas = citaService.listarCitasPorVeterinario(veterinarioId);
        Link selfLink = linkTo(methodOn(CitaController.class).listarCitasPorVeterinario(veterinarioId)).withSelfRel();
        return ResponseEntity.ok(toCollectionModel(citas, selfLink));
    }

    @GetMapping("/entre-fechas")
    @Operation(summary = "Buscar citas por rango de fechas", description = "Obtiene las citas entre dos fechas y horas ISO 8601.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Citas del rango obtenidas correctamente"),
            @ApiResponse(responseCode = "400", description = "El rango o formato de fecha es inválido")
    })
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarCitasEntreFechas(
            @Parameter(description = "Inicio del rango en formato ISO 8601", example = "2026-12-01T00:00:00")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam LocalDateTime inicio,
            @Parameter(description = "Fin del rango en formato ISO 8601", example = "2026-12-31T23:59:59")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam LocalDateTime fin) {
        List<Cita> citas = citaService.listarCitasEntreFechas(inicio, fin);
        Link selfLink = linkTo(methodOn(CitaController.class).listarCitasEntreFechas(inicio, fin)).withSelfRel();
        return ResponseEntity.ok(toCollectionModel(citas, selfLink));
    }

    private EntityModel<Cita> toModel(Cita cita) {
        EntityModel<Cita> model = EntityModel.of(cita);
        model.add(linkTo(methodOn(CitaController.class).obtenerCitaPorId(cita.getId())).withSelfRel());
        model.add(linkTo(methodOn(CitaController.class).listarTodasLasCitas()).withRel("citas"));
        model.add(linkTo(methodOn(CitaController.class).actualizarEstadoCita(cita.getId(), null)).withRel("actualizar-estado"));
        model.add(linkTo(methodOn(CitaController.class).cancelarCita(cita.getId())).withRel("cancelar"));

        if (cita.getMascota() != null && cita.getMascota().getId() != null) {
            Long mascotaId = cita.getMascota().getId();
            model.add(linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(mascotaId)).withRel("mascota"));
            model.add(linkTo(methodOn(ExpedienteMedicoController.class)
                    .listarRegistrosPorMascota(mascotaId)).withRel("expedientes"));
        }

        if (cita.getVeterinario() != null && cita.getVeterinario().getId() != null) {
            model.add(linkTo(methodOn(UsuarioController.class)
                    .obtenerUsuarioPorId(cita.getVeterinario().getId())).withRel("veterinario"));
        }

        return model;
    }

    private CollectionModel<EntityModel<Cita>> toCollectionModel(List<Cita> citas, Link selfLink) {
        return CollectionModel.of(citas.stream().map(this::toModel).toList(), selfLink);
    }
}
