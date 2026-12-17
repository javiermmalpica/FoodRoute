
package com.foodroute.controller;

import com.foodroute.dto.CrearResenaRequest;
import com.foodroute.service.ResenaService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import com.foodroute.dto.ResenaResponse;

import java.util.List;

import com.foodroute.dto.ResenaPropiaResponse;

import com.foodroute.service.UsuarioService;
import com.foodroute.model.RolUsuario;

import org.springframework.security.access.AccessDeniedException;

@RestController
@RequestMapping("/api/resenas")
public class ResenaController {

    private final ResenaService resenaService;
    private final UsuarioService usuarioService;

    public ResenaController(
            ResenaService resenaService,
            UsuarioService usuarioService) {

        this.resenaService = resenaService;
        this.usuarioService = usuarioService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> crearResena(
            @RequestBody CrearResenaRequest datos,
            HttpServletRequest request) {

        HttpSession sesion = request.getSession(false);

        // Comprobar si el usuario ha iniciado sesión
        if (sesion == null ||
                sesion.getAttribute("usuarioId") == null) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "error", "Debes iniciar sesión para publicar una reseña"
                    ));
        }

        // Obtener el usuario desde la sesión
        Long usuarioId = (Long) sesion.getAttribute("usuarioId");

        // Consultar el rol real del usuario
        RolUsuario rol;

        try {
            rol = usuarioService.obtenerRol(usuarioId);

        } catch (IllegalArgumentException e) {

            sesion.invalidate();

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "error", "La sesión ya no es válida"
                    ));
        }

        // Comprobar los permisos del usuario
        if (rol != RolUsuario.USUARIO) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "error", "Solo los usuarios particulares pueden publicar reseñas"
                    ));
        }

        try {
            Long resenaId = resenaService.crearResena(datos, usuarioId);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of(
                            "mensaje", "Reseña publicada correctamente",
                            "id", resenaId
                    ));

        } catch (AccessDeniedException e) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", e.getMessage()));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }


    @GetMapping("/restaurante/{restauranteId}")
    public ResponseEntity<?> obtenerResenas(
            @PathVariable Long restauranteId) {

        try {
            List<ResenaResponse> resenas =
                    resenaService.obtenerResenasRestaurante(restauranteId);

            return ResponseEntity.ok(resenas);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/mis-resenas")
    public ResponseEntity<?> obtenerResenasPropias(
            HttpServletRequest request) {

        HttpSession sesion = request.getSession(false);

        // Comprobar si el usuario está autenticado
        if (sesion == null ||
                sesion.getAttribute("usuarioId") == null) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "error", "Debes iniciar sesión"
                    ));
        }

        // Obtener el identificador desde la sesión
        Long usuarioId = (Long) sesion.getAttribute("usuarioId");

        try {

            List<ResenaPropiaResponse> resenas =
                    resenaService.obtenerResenasPropias(usuarioId);

            return ResponseEntity.ok(resenas);

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

}
