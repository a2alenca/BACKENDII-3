package com.minimarket.controller;

import com.minimarket.entity.Usuario;
import com.minimarket.service.UsuarioService;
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
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuario", description = "Endpoints para la gestión administrativa de usuarios y roles del sistema")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @Operation(summary = "Listar usuarios registrados", description = "Retorna la lista de cuentas activas en la aplicación con sus respectivos enlaces dinámicos")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de usuarios recuperada exitosamente")
    })
    @GetMapping
    public CollectionModel<EntityModel<Usuario>> listarUsuarios() {

        List<EntityModel<Usuario>> usuarios = usuarioService.findAll().stream()
                .map(user -> EntityModel.of(
                        user,
                        linkTo(methodOn(UsuarioController.class)
                                .obtenerUsuarioPorId(user.getId()))
                                .withSelfRel()
                ))
                .collect(Collectors.toList());

        return CollectionModel.of(
                usuarios,
                linkTo(methodOn(UsuarioController.class).listarUsuarios()).withSelfRel()
        );
    }

    @Operation(summary = "Obtener usuario por ID", description = "Busca una cuenta específica y genera enlaces hipermedia para sus operaciones lógicas")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuario localizado correctamente"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado en la base de datos")
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Usuario>> obtenerUsuarioPorId(@PathVariable Long id) {

        Optional<Usuario> usuario = usuarioService.findById(id);

        if (usuario.isPresent()) {

            EntityModel<Usuario> model = EntityModel.of(
                    usuario.get(),
                    linkTo(methodOn(UsuarioController.class)
                            .obtenerUsuarioPorId(id))
                            .withSelfRel(),
                    linkTo(methodOn(UsuarioController.class)
                            .listarUsuarios())
                            .withRel("todos-los-usuarios")
            );

            return ResponseEntity.ok(model);
        }

        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Agregar un nuevo usuario", description = "Registra una nueva cuenta de acceso en el sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Usuario creado de forma exitosa")
    })
    @PostMapping
    public EntityModel<Usuario> guardarUsuario(@RequestBody Usuario usuario) {

        Usuario nuevoUsuario = usuarioService.save(usuario);

        return EntityModel.of(
                nuevoUsuario,
                linkTo(methodOn(UsuarioController.class)
                        .obtenerUsuarioPorId(nuevoUsuario.getId()))
                        .withSelfRel(),
                linkTo(methodOn(UsuarioController.class)
                        .listarUsuarios())
                        .withRel("todos-los-usuarios")
        );
    }

    @Operation(summary = "Actualizar usuario existente", description = "Modifica las credenciales o datos de un perfil basándose en su ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cuenta de usuario actualizada correctamente"),
            @ApiResponse(responseCode = "404", description = "Usuario no localizado para modificar")
    })
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Usuario>> actualizarUsuario(
            @PathVariable Long id,
            @RequestBody Usuario usuario) {

        Optional<Usuario> usuarioExistente = usuarioService.findById(id);

        if (usuarioExistente.isPresent()) {

            usuario.setId(id);
            Usuario actualizado = usuarioService.save(usuario);

            EntityModel<Usuario> model = EntityModel.of(
                    actualizado,
                    linkTo(methodOn(UsuarioController.class)
                            .obtenerUsuarioPorId(id))
                            .withSelfRel(),
                    linkTo(methodOn(UsuarioController.class)
                            .listarUsuarios())
                            .withRel("todos-los-usuarios")
            );

            return ResponseEntity.ok(model);
        }

        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Eliminar un usuario", description = "Remueve permanentemente una cuenta de usuario del sistema usando su ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Usuario eliminado con éxito"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarUsuario(@PathVariable Long id) {

        Optional<Usuario> usuario = usuarioService.findById(id);

        if (usuario.isPresent()) {
            usuarioService.deleteById(id);
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }
}