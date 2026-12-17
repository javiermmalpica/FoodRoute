package com.foodroute.controller;

import com.foodroute.model.Restaurante;
import com.foodroute.repository.RestauranteRepository;
import com.foodroute.service.RestauranteService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import com.foodroute.dto.RestauranteResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;

import java.util.Map;

import com.foodroute.dto.RestauranteRequest;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.web.bind.annotation.DeleteMapping;

@RestController
@RequestMapping("/api/restaurantes")
public class RestauranteController {

    private final RestauranteRepository restauranteRepository;
    private final RestauranteService restauranteService;

    public RestauranteController(
            RestauranteRepository restauranteRepository,
            RestauranteService restauranteService) {

        this.restauranteRepository = restauranteRepository;
        this.restauranteService = restauranteService;
    }

    // Consultar todos los restaurantes públicos
    @GetMapping
    public List<Restaurante> obtenerRestaurantes() {
        return restauranteRepository.findAll();
    }

    // Consultar los restaurantes del establecimiento autenticado
    @GetMapping("/mis-restaurantes")
    public ResponseEntity<?> obtenerRestaurantesPropios(
            HttpServletRequest request) {

        // 1. Comprobar si existe una sesión autenticada
        HttpSession sesion = request.getSession(false);

        if (sesion == null || sesion.getAttribute("usuarioId") == null) {
            return ResponseEntity.status(401)
                    .body(Map.of("error", "Debes iniciar sesión"));
        }

        // 2. Obtener el identificador del usuario autenticado
        Long usuarioId = (Long) sesion.getAttribute("usuarioId");

        try {

            // 3. Consultar los restaurantes propios
            List<RestauranteResponse> restaurantes =
                    restauranteService.obtenerRestaurantesPropios(usuarioId);

            return ResponseEntity.ok(restaurantes);

        } catch (AccessDeniedException e) {

            return ResponseEntity.status(403)
                    .body(Map.of("error", e.getMessage()));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // Crear un restaurante del establecimiento autenticado
    @PostMapping
    public ResponseEntity<?> crearRestaurante(
            @RequestBody RestauranteRequest datos,
            HttpServletRequest request) {

        // 1. Comprobar si existe una sesión autenticada
        HttpSession sesion = request.getSession(false);

        if (sesion == null || sesion.getAttribute("usuarioId") == null) {
            return ResponseEntity.status(401)
                    .body(Map.of("error", "Debes iniciar sesión"));
        }

        // 2. Obtener el identificador del usuario autenticado
        Long usuarioId = (Long) sesion.getAttribute("usuarioId");

        try {

            // 3. Crear el restaurante
            RestauranteResponse restaurante =
                    restauranteService.crearRestaurante(datos, usuarioId);

            return ResponseEntity.status(201).body(restaurante);

        } catch (AccessDeniedException e) {

            return ResponseEntity.status(403)
                    .body(Map.of("error", e.getMessage()));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // Actualizar un restaurante del establecimiento autenticado
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarRestaurante(
            @PathVariable("id") Long restauranteId,
            @RequestBody RestauranteRequest datos,
            HttpServletRequest request) {

        // 1. Comprobar si existe una sesión autenticada
        HttpSession sesion = request.getSession(false);

        if (sesion == null || sesion.getAttribute("usuarioId") == null) {
            return ResponseEntity.status(401)
                    .body(Map.of("error", "Debes iniciar sesión"));
        }

        // 2. Obtener el identificador del usuario autenticado
        Long usuarioId = (Long) sesion.getAttribute("usuarioId");

        try {

            // 3. Actualizar el restaurante
            RestauranteResponse restaurante =
                    restauranteService.actualizarRestaurante(
                            restauranteId, datos, usuarioId);

            return ResponseEntity.ok(restaurante);

        } catch (AccessDeniedException e) {

            return ResponseEntity.status(403)
                    .body(Map.of("error", e.getMessage()));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // Eliminar un restaurante del establecimiento autenticado
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarRestaurante(
            @PathVariable("id") Long restauranteId,
            HttpServletRequest request) {

        // 1. Comprobar si existe una sesión autenticada
        HttpSession sesion = request.getSession(false);

        if (sesion == null || sesion.getAttribute("usuarioId") == null) {
            return ResponseEntity.status(401)
                    .body(Map.of("error", "Debes iniciar sesión"));
        }

        // 2. Obtener el identificador del usuario autenticado
        Long usuarioId = (Long) sesion.getAttribute("usuarioId");

        try {

            // 3. Eliminar el restaurante
            restauranteService.eliminarRestaurante(
                    restauranteId, usuarioId);

            return ResponseEntity.noContent().build();

        } catch (AccessDeniedException e) {

            return ResponseEntity.status(403)
                    .body(Map.of("error", e.getMessage()));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));

        } catch (IllegalStateException e) {

            return ResponseEntity.status(409)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}