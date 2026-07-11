package com.minimarket.controller;

import com.minimarket.entity.Carrito;
import com.minimarket.service.CarritoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/carrito")
@Tag(name = "Carrito", description = "Endpoints para la gestión de productos en el carrito de compras")
public class CarritoController {

    @Autowired
    private CarritoService carritoService;

    @Operation(summary = "Listar elementos del carrito", description = "Retorna todos los ítems agregados al carrito de compras con sus enlaces dinámicos")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Contenido del carrito recuperado exitosamente")
    })
    @GetMapping
    public CollectionModel<EntityModel<Carrito>> listarCarrito() {
        List<EntityModel<Carrito>> items = carritoService.findAll().stream()
                .map(item -> EntityModel.of(item,
                        linkTo(methodOn(CarritoController.class).obtenerCarritoPorId(item.getId())).withSelfRel()))
                .collect(Collectors.toList());

        return CollectionModel.of(items,
                linkTo(methodOn(CarritoController.class).listarCarrito()).withSelfRel());
    }

    @Operation(summary = "Obtener elemento del carrito por ID", description = "Devuelve los detalles de un ítem específico dentro del carrito")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Elemento encontrado"),
            @ApiResponse(responseCode = "404", description = "Elemento no localizado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Carrito>> obtenerCarritoPorId(@PathVariable Long id) {
        Carrito carrito = carritoService.findById(id);
        if (carrito != null) {
            EntityModel<Carrito> model = EntityModel.of(carrito,
                    linkTo(methodOn(CarritoController.class).obtenerCarritoPorId(id)).withSelfRel(),
                    linkTo(methodOn(CarritoController.class).listarCarrito()).withRel("ver-carrito"));
            return ResponseEntity.ok(model);
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Agregar producto al carrito", description = "Registra un nuevo ítem en el carrito de compras")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Producto agregado correctamente")
    })
    @PostMapping
    public EntityModel<Carrito> agregarProductoAlCarrito(@RequestBody Carrito carrito) {
        Carrito nuevoItem = carritoService.save(carrito);
        return EntityModel.of(nuevoItem,
                linkTo(methodOn(CarritoController.class).obtenerCarritoPorId(nuevoItem.getId())).withSelfRel(),
                linkTo(methodOn(CarritoController.class).listarCarrito()).withRel("ver-carrito"));
    }

    @Operation(summary = "Actualizar cantidad o datos de un elemento", description = "Modifica los detalles de un producto ya agregado al carrito")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Carrito actualizado correctamente"),
            @ApiResponse(responseCode = "404", description = "Elemento no encontrado")
    })
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Carrito>> actualizarCarrito(@PathVariable Long id, @RequestBody Carrito carrito) {
        Carrito existente = carritoService.findById(id);
        if (existente != null) {
            carrito.setId(id);
            Carrito actualizado = carritoService.save(carrito);
            EntityModel<Carrito> model = EntityModel.of(actualizado,
                    linkTo(methodOn(CarritoController.class).obtenerCarritoPorId(id)).withSelfRel());
            return ResponseEntity.ok(model);
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Eliminar producto del carrito", description = "Quita definitivamente un elemento del carrito de compras basándose en su ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Producto removido con éxito"),
            @ApiResponse(responseCode = "404", description = "Elemento no encontrado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProductoDelCarrito(@PathVariable Long id) {
        Carrito carrito = carritoService.findById(id);
        if (carrito != null) {
            carritoService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}