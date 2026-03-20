package com.payflow.usuario_service.controller;


import com.payflow.usuario_service.model.Usuario;
import com.payflow.usuario_service.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 *
 * Los códigos que usamos y por qué:
 * 200 OK — ResponseEntity.ok()
 *
 * "Todo salió bien y aquí está lo que pediste."
 * Lo usamos cuando encontramos un usuario o listamos todos.
 *
 * 201 Created — ResponseEntity.status(HttpStatus.CREATED)
 *
 * "Todo salió bien y creé un nuevo recurso."
 * Lo usamos específicamente cuando creamos un usuario nuevo. Es más preciso que un 200 porque indica que algo fue creado.
 *
 * 204 No Content — ResponseEntity.noContent()
 *
 * "Todo salió bien pero no tengo nada que devolverte."
 * Lo usamos al eliminar — la operación fue exitosa pero no hay cuerpo de respuesta porque el recurso ya no existe.
 *
 * 400 Bad Request — ResponseEntity.badRequest()
 *
 * "La petición tiene algo malo — por ejemplo email duplicado."
 * Lo usamos cuando el cliente envía datos inválidos.
 *
 * 404 Not Found — ResponseEntity.notFound()
 *
 * "No encontré lo que buscas."
 * Lo usamos cuando buscan un usuario por ID que no existe.
 * **/

@RestController
@RequestMapping("/usuarios")
@RequiredArgsConstructor
public class UsuarioController
{
    private final UsuarioService usuarioService;

    @GetMapping
    public ResponseEntity<List<Usuario>> listarTodos()
    {
        return ResponseEntity.ok(usuarioService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Usuario> buscarPorId(@PathVariable Long id)
    {
        return usuarioService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Usuario> crear(@RequestBody Usuario usuario)
    {
        try {
            Usuario nuevo = usuarioService.crear(usuario);
            return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id)
    {
        usuarioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

}
