package com.minimarket.controller;

import com.minimarket.entity.Inventario;
import com.minimarket.service.InventarioService;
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
@RequestMapping("/api/inventario")
@Tag(name = "Inventario", description = "Endpoints para la gestión y auditoría de movimientos de stock")
public class InventarioController {

    @Autowired
    private InventarioService inventarioService;

    @Operation(summary = "Listar movimientos de inventario", description = "Retorna el historial completo de stock registrado con sus enlaces dinámicos")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Historial de movimientos recuperado exitosamente")
    })
    @GetMapping
    public CollectionModel<EntityModel<Inventario>> listarMovimientosDeInventario() {
        List<EntityModel<Inventario>> movimientos = inventarioService.findAll().stream()
                .map(mov -> EntityModel.of(mov,
                        linkTo(methodOn(InventarioController.class).obtenerMovimientoPorId(mov.getId())).withSelfRel()))
                .collect(Collectors.toList());

        return CollectionModel.of(movimientos,
                linkTo(methodOn(InventarioController.class).listarMovimientosDeInventario()).withSelfRel());
    }

    @Operation(summary = "Obtener movimiento de inventario por ID", description = "Devuelve los detalles de un registro de stock específico")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Movimiento localizado"),
            @ApiResponse(responseCode = "404", description = "Movimiento no encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Inventario>> obtenerMovimientoPorId(@PathVariable Long id) {
        Inventario inventario = inventarioService.findById(id);
        if (inventario != null) {
            EntityModel<Inventario> model = EntityModel.of(inventario,
                    linkTo(methodOn(InventarioController.class).obtenerMovimientoPorId(id)).withSelfRel(),
                    linkTo(methodOn(InventarioController.class).listarMovimientosDeInventario()).withRel("historial-inventario"));
            return ResponseEntity.ok(model);
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Registrar nuevo movimiento", description = "Crea un nuevo registro de entrada o salida de productos en el almacén")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Movimiento procesado correctamente")
    })
    @PostMapping
    public EntityModel<Inventario> registrarMovimiento(@RequestBody Inventario inventario) {
        Inventario nuevoMovimiento = inventarioService.save(inventario);
        return EntityModel.of(nuevoMovimiento,
                linkTo(methodOn(InventarioController.class).obtenerMovimientoPorId(nuevoMovimiento.getId())).withSelfRel(),
                linkTo(methodOn(InventarioController.class).listarMovimientosDeInventario()).withRel("historial-inventario"));
    }

    @Operation(summary = "Actualizar movimiento existente", description = "Modifica los datos de una transacción de inventario basándose en su ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Registro de inventario actualizado"),
            @ApiResponse(responseCode = "404", description = "Movimiento no encontrado")
    })
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Inventario>> actualizarMovimiento(@PathVariable Long id, @RequestBody Inventario inventario) {
        Inventario existente = inventarioService.findById(id);
        if (existente != null) {
            inventario.setId(id);
            Inventario actualizado = inventarioService.save(inventario);
            EntityModel<Inventario> model = EntityModel.of(actualizado,
                    linkTo(methodOn(InventarioController.class).obtenerMovimientoPorId(id)).withSelfRel());
            return ResponseEntity.ok(model);
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Eliminar un registro de inventario", description = "Remueve una transacción de stock del sistema usando su ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Registro eliminado con éxito"),
            @ApiResponse(responseCode = "404", description = "Movimiento no localizado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarMovimiento(@PathVariable Long id) {
        Inventario inventario = inventarioService.findById(id);
        if (inventario != null) {
            inventarioService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}