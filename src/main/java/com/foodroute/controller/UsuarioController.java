
package com.foodroute.controller;

import com.foodroute.dto.RegistroUsuarioRequest;
import com.foodroute.service.UsuarioService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import com.foodroute.dto.LoginUsuarioRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import com.foodroute.dto.PerfilUsuarioResponse;
import com.foodroute.dto.ActualizarPerfilRequest;
import com.foodroute.model.RolUsuario;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping("/registro")
    public ResponseEntity<Map<String, Object>> registrar(
            @RequestBody RegistroUsuarioRequest datos) {

        try {
            Long id = usuarioService.registrarUsuario(datos);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of(
                            "mensaje", "Usuario registrado correctamente",
                            "id", id
                    ));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @RequestBody LoginUsuarioRequest datos,
            HttpServletRequest request) {

        try {
            Long usuarioId = usuarioService.comprobarCredenciales(datos);

            // Obtener el rol real del usuario
            RolUsuario rol = usuarioService.obtenerRol(usuarioId);

            // Invalidar una sesión anterior si existe
            HttpSession anterior = request.getSession(false);

            if (anterior != null) {
                anterior.invalidate();
            }

            // Crear una nueva sesión para el usuario
            HttpSession sesion = request.getSession(true);
            request.changeSessionId();

            sesion.setAttribute("usuarioId", usuarioId);

            return ResponseEntity.ok(Map.of(
                    "mensaje", "Inicio de sesión correcto",
                    "usuarioId", usuarioId,
                    "rol", rol
            ));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "error", "Correo o contraseña incorrectos"
                    ));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(
            HttpServletRequest request) {

        HttpSession sesion = request.getSession(false);

        if (sesion != null) {
            sesion.invalidate();
        }

        return ResponseEntity.ok(Map.of(
                "mensaje", "Sesión cerrada correctamente"
        ));
    }

    @GetMapping("/sesion")
    public ResponseEntity<Map<String, Object>> comprobarSesion(
            HttpServletRequest request) {

        HttpSession sesion = request.getSession(false);

        if (sesion == null ||
                sesion.getAttribute("usuarioId") == null) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("autenticado", false));
        }

        Long usuarioId = (Long) sesion.getAttribute("usuarioId");

        try {

            // Obtener el rol actualizado desde la base de datos
            RolUsuario rol = usuarioService.obtenerRol(usuarioId);

            return ResponseEntity.ok(Map.of(
                    "autenticado", true,
                    "usuarioId", usuarioId,
                    "rol", rol
            ));

        } catch (IllegalArgumentException e) {

            // Invalidar la sesión si el usuario ya no existe
            sesion.invalidate();

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("autenticado", false));
        }
    }

    @GetMapping("/perfil")
    public ResponseEntity<?> obtenerPerfil(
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

            PerfilUsuarioResponse perfil =
                    usuarioService.obtenerPerfil(usuarioId);

            return ResponseEntity.ok(perfil);

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/perfil")
    public ResponseEntity<?> actualizarPerfil(
            @RequestBody ActualizarPerfilRequest datos,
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

            PerfilUsuarioResponse perfil =
                    usuarioService.actualizarPerfil(usuarioId, datos);

            return ResponseEntity.ok(perfil);

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

}
