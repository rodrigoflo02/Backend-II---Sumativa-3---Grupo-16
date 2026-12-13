package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Venta;
import com.petsalud.backendpetsalud.service.VentaService;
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
@RequestMapping("/api/ventas")
@Tag(name = "Ventas", description = "Registro y consulta de ventas")
public class VentaController {

    @Autowired
    private VentaService ventaService;

    @PostMapping
    @Operation(summary = "Registrar una venta", description = "Registra una venta para un usuario a partir de los identificadores de productos.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Venta registrada correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos de venta inválidos"),
            @ApiResponse(responseCode = "500", description = "No fue posible registrar la venta")
    })
    public ResponseEntity<EntityModel<Venta>> realizarVenta(
            @Parameter(description = "Identificador del usuario comprador", example = "1") @RequestParam Long usuarioId,
            @RequestBody List<Long> productosIds) {
        Venta nuevaVenta = ventaService.realizarVenta(usuarioId, productosIds);
        return ResponseEntity.ok(toModel(nuevaVenta));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una venta", description = "Busca una venta por su identificador.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Venta encontrada"),
            @ApiResponse(responseCode = "404", description = "No existe una venta con ese identificador")
    })
    public ResponseEntity<EntityModel<Venta>> obtenerVentaPorId(@PathVariable Long id) {
        return ventaService.obtenerVentaPorId(id)
                .map(this::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/usuario/{usuarioId}")
    @Operation(summary = "Listar ventas de un usuario", description = "Obtiene las ventas realizadas por un usuario.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ventas del usuario obtenidas correctamente")
    })
    public ResponseEntity<CollectionModel<EntityModel<Venta>>> listarVentasPorUsuario(@PathVariable Long usuarioId) {
        List<Venta> ventas = ventaService.listarVentasPorUsuario(usuarioId);
        Link selfLink = linkTo(methodOn(VentaController.class).listarVentasPorUsuario(usuarioId)).withSelfRel();
        return ResponseEntity.ok(toCollectionModel(ventas, selfLink));
    }

    @GetMapping
    @Operation(summary = "Listar todas las ventas", description = "Obtiene todas las ventas registradas.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de ventas obtenida correctamente")
    })
    public ResponseEntity<CollectionModel<EntityModel<Venta>>> listarTodasLasVentas() {
        List<Venta> ventas = ventaService.listarTodasLasVentas();
        Link selfLink = linkTo(methodOn(VentaController.class).listarTodasLasVentas()).withSelfRel();
        return ResponseEntity.ok(toCollectionModel(ventas, selfLink));
    }

    private EntityModel<Venta> toModel(Venta venta) {
        EntityModel<Venta> model = EntityModel.of(venta);
        model.add(linkTo(methodOn(VentaController.class).obtenerVentaPorId(venta.getId())).withSelfRel());
        model.add(linkTo(methodOn(VentaController.class).listarTodasLasVentas()).withRel("ventas"));
        if (venta.getUsuario() != null && venta.getUsuario().getId() != null) {
            Long usuarioId = venta.getUsuario().getId();
            model.add(linkTo(methodOn(VentaController.class).listarVentasPorUsuario(usuarioId))
                    .withRel("ventas-del-usuario"));
            model.add(linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(usuarioId))
                    .withRel("usuario"));
        }
        model.add(linkTo(methodOn(ProductoController.class).listarProductos()).withRel("productos"));
        return model;
    }

    private CollectionModel<EntityModel<Venta>> toCollectionModel(List<Venta> ventas, Link selfLink) {
        return CollectionModel.of(ventas.stream().map(this::toModel).toList(), selfLink);
    }
}
