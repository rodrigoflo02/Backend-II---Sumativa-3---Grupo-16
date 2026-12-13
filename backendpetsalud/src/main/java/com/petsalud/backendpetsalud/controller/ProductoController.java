package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.service.ProductoService;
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
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "Administración del catálogo de productos")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @PostMapping
    @Operation(summary = "Agregar un producto", description = "Agrega un producto al catálogo.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Producto agregado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "500", description = "No fue posible agregar el producto")
    })
    public ResponseEntity<EntityModel<Producto>> agregarProducto(@RequestBody Producto producto) {
        Producto nuevoProducto = productoService.agregarProducto(producto);
        return ResponseEntity.ok(toModel(nuevoProducto));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un producto", description = "Busca un producto por su identificador.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Producto encontrado"),
            @ApiResponse(responseCode = "404", description = "No existe un producto con ese identificador")
    })
    public ResponseEntity<EntityModel<Producto>> obtenerProductoPorId(@PathVariable Long id) {
        return productoService.obtenerProductoPorId(id)
                .map(this::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un producto", description = "Actualiza la información de un producto.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Producto actualizado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "500", description = "No fue posible actualizar el producto")
    })
    public ResponseEntity<EntityModel<Producto>> actualizarProducto(@PathVariable Long id, @RequestBody Producto producto) {
        Producto productoActualizado = productoService.actualizarProducto(id, producto);
        return ResponseEntity.ok(toModel(productoActualizado));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un producto", description = "Elimina el producto indicado.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Producto eliminado correctamente")
    })
    public ResponseEntity<Void> eliminarProducto(@PathVariable Long id) {
        productoService.eliminarProducto(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @Operation(summary = "Listar productos", description = "Obtiene todos los productos disponibles.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de productos obtenida correctamente")
    })
    public ResponseEntity<CollectionModel<EntityModel<Producto>>> listarProductos() {
        List<Producto> productos = productoService.listarProductos();
        Link selfLink = linkTo(methodOn(ProductoController.class).listarProductos()).withSelfRel();
        return ResponseEntity.ok(toCollectionModel(productos, selfLink));
    }

    @GetMapping("/categoria")
    @Operation(summary = "Buscar productos por categoría", description = "Filtra los productos por categoría.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Productos de la categoría obtenidos correctamente")
    })
    public ResponseEntity<CollectionModel<EntityModel<Producto>>> listarProductosPorCategoria(
            @Parameter(description = "Nombre de la categoría", example = "Alimentos") @RequestParam String categoria) {
        List<Producto> productos = productoService.listarProductosPorCategoria(categoria);
        Link selfLink = linkTo(methodOn(ProductoController.class)
                .listarProductosPorCategoria(categoria)).withSelfRel();
        return ResponseEntity.ok(toCollectionModel(productos, selfLink));
    }

    @GetMapping("/stock-bajo")
    @Operation(summary = "Buscar productos con stock bajo", description = "Lista los productos cuyo stock es igual o inferior al límite indicado.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Productos con stock bajo obtenidos correctamente"),
            @ApiResponse(responseCode = "400", description = "El límite de stock es inválido")
    })
    public ResponseEntity<CollectionModel<EntityModel<Producto>>> listarProductosConStockBajo(
            @Parameter(description = "Límite de unidades para considerar stock bajo", example = "5") @RequestParam Integer cantidad) {
        List<Producto> productos = productoService.listarProductosConStockBajo(cantidad);
        Link selfLink = linkTo(methodOn(ProductoController.class)
                .listarProductosConStockBajo(cantidad)).withSelfRel();
        return ResponseEntity.ok(toCollectionModel(productos, selfLink));
    }

    private EntityModel<Producto> toModel(Producto producto) {
        return EntityModel.of(producto,
                linkTo(methodOn(ProductoController.class).obtenerProductoPorId(producto.getId())).withSelfRel(),
                linkTo(methodOn(ProductoController.class).listarProductos()).withRel("productos"),
                linkTo(methodOn(ProductoController.class)
                        .actualizarProducto(producto.getId(), null)).withRel("actualizar"),
                linkTo(methodOn(ProductoController.class)
                        .eliminarProducto(producto.getId())).withRel("eliminar"));
    }

    private CollectionModel<EntityModel<Producto>> toCollectionModel(List<Producto> productos, Link selfLink) {
        return CollectionModel.of(productos.stream().map(this::toModel).toList(), selfLink);
    }
}
