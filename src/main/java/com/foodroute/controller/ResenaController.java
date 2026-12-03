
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

@RestController
@RequestMapping("/api/resenas")
public class ResenaController {

    private final ResenaService resenaService;

    public ResenaController(ResenaService resenaService) {
        this.resenaService = resenaService;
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

        try {
            Long resenaId = resenaService.crearResena(datos, usuarioId);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of(
                            "mensaje", "Reseña publicada correctamente",
                            "id", resenaId
                    ));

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

}
