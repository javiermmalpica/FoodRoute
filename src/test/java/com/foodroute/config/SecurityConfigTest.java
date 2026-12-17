package com.foodroute.config;

import com.foodroute.dto.CrearResenaRequest;
import com.foodroute.dto.LoginUsuarioRequest;
import com.foodroute.dto.RegistroUsuarioRequest;
import com.foodroute.repository.RestauranteRepository;
import com.foodroute.service.ResenaService;
import com.foodroute.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.foodroute.dto.ActualizarPerfilRequest;
import com.foodroute.dto.PerfilUsuarioResponse;
import com.foodroute.dto.ResenaPropiaResponse;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import com.foodroute.model.RolUsuario;

import com.foodroute.dto.RestauranteRequest;
import com.foodroute.dto.RestauranteResponse;
import com.foodroute.service.RestauranteService;

import org.junit.jupiter.api.DisplayName;
import org.springframework.security.access.AccessDeniedException;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UsuarioService usuarioService;

    @MockitoBean
    private ResenaService resenaService;

    @MockitoBean
    private RestauranteRepository restauranteRepository;

    @MockitoBean
    private RestauranteService restauranteService;

    // Datos de prueba para el registro
    private String datosRegistro() {
        return """
                {
                    "nombre": "Usuario Seguridad",
                    "email": "seguridad@example.com",
                    "password": "Password123"
                }
                """;
    }

    // Datos de prueba para el inicio de sesión
    private String datosLogin() {
        return """
                {
                    "email": "seguridad@example.com",
                    "password": "Password123"
                }
                """;
    }

    // Datos de prueba para publicar una reseña
    private String datosResena() {
        return """
                {
                    "restauranteId": 1,
                    "puntuacion": 5,
                    "comentario": "Prueba automatizada CSRF"
                }
                """;
    }

    // Crear una sesión autenticada
    private MockHttpSession crearSesion() {

        MockHttpSession sesion = new MockHttpSession();

        sesion.setAttribute("usuarioId", 1L);

        return sesion;
    }

    // PS-01: Acceso público al listado de restaurantes
    @Test
    void consultarRestaurantesSinAutenticacion()
            throws Exception {

        when(restauranteRepository.findAll())
                .thenReturn(List.of());

        mockMvc.perform(get("/api/restaurantes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        verify(restauranteRepository).findAll();
    }

    // PS-02: Obtener el token CSRF
    @Test
    void obtenerTokenCsrfCorrectamente() throws Exception {

        mockMvc.perform(get("/api/csrf"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.headerName")
                        .value("X-CSRF-TOKEN"))
                .andExpect(jsonPath("$.parameterName")
                        .value("_csrf"))
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    // PS-03: Registro sin token CSRF
    @Test
    void registrarUsuarioSinTokenCsrf() throws Exception {

        mockMvc.perform(post("/api/usuarios/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosRegistro()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(usuarioService);
    }

    // PS-04: Registro con token CSRF inválido
    @Test
    void registrarUsuarioConTokenInvalido() throws Exception {

        mockMvc.perform(post("/api/usuarios/registro")
                        .with(csrf().asHeader().useInvalidToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosRegistro()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(usuarioService);
    }

    // PS-05: Registro con token CSRF válido
    @Test
    void registrarUsuarioConTokenValido() throws Exception {

        when(usuarioService.registrarUsuario(
                any(RegistroUsuarioRequest.class)))
                .thenReturn(1L);

        mockMvc.perform(post("/api/usuarios/registro")
                        .with(csrf().asHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosRegistro()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.mensaje")
                        .value("Usuario registrado correctamente"));

        verify(usuarioService).registrarUsuario(
                argThat(datos -> datos.getRol() == RolUsuario.USUARIO)
        );
    }

    // PS-06: Inicio de sesión sin token CSRF
    @Test
    void iniciarSesionSinTokenCsrf() throws Exception {

        mockMvc.perform(post("/api/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosLogin()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(usuarioService);
    }

    // PS-07: Inicio de sesión con token válido
    @Test
    void iniciarSesionConTokenValido() throws Exception {

        when(usuarioService.comprobarCredenciales(
                any(LoginUsuarioRequest.class)))
                .thenReturn(1L);

        when(usuarioService.obtenerRol(1L))
                .thenReturn(RolUsuario.USUARIO);

        mockMvc.perform(post("/api/usuarios/login")
                        .with(csrf().asHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosLogin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuarioId").value(1))
                .andExpect(jsonPath("$.rol").value("USUARIO"))
                .andExpect(request()
                        .sessionAttribute("usuarioId", 1L));

        verify(usuarioService)
                .comprobarCredenciales(any(LoginUsuarioRequest.class));

        verify(usuarioService).obtenerRol(1L);
    }

    // PS-08: Cierre de sesión sin token CSRF
    @Test
    void cerrarSesionSinTokenCsrf() throws Exception {

        MockHttpSession sesion = crearSesion();

        mockMvc.perform(post("/api/usuarios/logout")
                        .session(sesion))
                .andExpect(status().isForbidden());

        // La sesión debe seguir siendo válida
        assertFalse(sesion.isInvalid());
        assertEquals(1L, sesion.getAttribute("usuarioId"));
    }

    // PS-09: Cierre de sesión con token inválido
    @Test
    void cerrarSesionConTokenInvalido() throws Exception {

        MockHttpSession sesion = crearSesion();

        mockMvc.perform(post("/api/usuarios/logout")
                        .session(sesion)
                        .with(csrf().asHeader().useInvalidToken()))
                .andExpect(status().isForbidden());

        assertFalse(sesion.isInvalid());
        assertEquals(1L, sesion.getAttribute("usuarioId"));
    }

    // PS-10: Cierre de sesión con token válido
    @Test
    void cerrarSesionConTokenValido() throws Exception {

        MockHttpSession sesion = crearSesion();

        mockMvc.perform(post("/api/usuarios/logout")
                        .session(sesion)
                        .with(csrf().asHeader()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje")
                        .value("Sesión cerrada correctamente"));

        assertTrue(sesion.isInvalid());
    }

    // PS-11: Publicar reseña sin token CSRF
    @Test
    void publicarResenaSinTokenCsrf() throws Exception {

        mockMvc.perform(post("/api/resenas")
                        .session(crearSesion())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosResena()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(resenaService);
    }

    // PS-12: Publicar reseña con sesión y token válido
    @Test
    void publicarResenaConTokenValido() throws Exception {

        when(usuarioService.obtenerRol(1L))
                .thenReturn(RolUsuario.USUARIO);

        when(resenaService.crearResena(
                any(CrearResenaRequest.class), eq(1L)))
                .thenReturn(10L);

        mockMvc.perform(post("/api/resenas")
                        .session(crearSesion())
                        .with(csrf().asHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosResena()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.mensaje")
                        .value("Reseña publicada correctamente"));

        verify(usuarioService).obtenerRol(1L);

        verify(resenaService).crearResena(
                any(CrearResenaRequest.class), eq(1L));
    }

    // PS-13: Token válido pero usuario no autenticado
    @Test
    void publicarResenaSinAutenticacionConTokenValido()
            throws Exception {

        mockMvc.perform(post("/api/resenas")
                        .with(csrf().asHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosResena()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error")
                        .value("Debes iniciar sesión para publicar una reseña"));

        verifyNoInteractions(resenaService);
    }

    // MÉTODOS AUXILIARES DEL MÓDULO DE PERFILES

    private String datosActualizarPerfil() {

        return """
                {
                    "nombre": "Usuario Actualizado",
                    "ciudad": "Huelva"
                }
                """;
    }

    private PerfilUsuarioResponse datosPerfil() {

        return new PerfilUsuarioResponse(
                1L,
                "Usuario Seguridad",
                "seguridad@example.com",
                "Sevilla",
                LocalDateTime.of(2026, 12, 16, 10, 0)
        );
    }

    private PerfilUsuarioResponse datosPerfilActualizado() {

        return new PerfilUsuarioResponse(
                1L,
                "Usuario Actualizado",
                "seguridad@example.com",
                "Huelva",
                LocalDateTime.of(2026, 12, 16, 10, 0)
        );
    }

    // PS-14: Consultar perfil sin autenticación
    @Test
    void consultarPerfilSinAutenticacion() throws Exception {

        // 1. Ejecutar la petición sin sesión autenticada
        mockMvc.perform(get("/api/usuarios/perfil"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error")
                        .value("Debes iniciar sesión"));

        // 2. Comprobar que no se llama al servicio
        verifyNoInteractions(usuarioService);
    }

    // PS-15: Consultar perfil autenticado
    @Test
    void consultarPerfilAutenticado() throws Exception {

        // 1. Simular la respuesta del servicio
        when(usuarioService.obtenerPerfil(1L))
                .thenReturn(datosPerfil());

        // 2. Ejecutar la petición con sesión autenticada
        mockMvc.perform(get("/api/usuarios/perfil")
                        .session(crearSesion()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre")
                        .value("Usuario Seguridad"))
                .andExpect(jsonPath("$.email")
                        .value("seguridad@example.com"))
                .andExpect(jsonPath("$.ciudad").value("Sevilla"))
                .andExpect(jsonPath("$.fechaRegistro").exists())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        // 3. Verificar la llamada al servicio
        verify(usuarioService).obtenerPerfil(1L);
    }

    // PS-16: Actualizar perfil sin token CSRF
    @Test
    void actualizarPerfilSinTokenCsrf() throws Exception {

        // 1. Crear una sesión autenticada
        MockHttpSession sesion = crearSesion();

        // 2. Ejecutar la petición PUT sin token CSRF
        mockMvc.perform(put("/api/usuarios/perfil")
                        .session(sesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosActualizarPerfil()))
                .andExpect(status().isForbidden());

        // 3. Comprobar que no se llama al servicio
        verifyNoInteractions(usuarioService);

        // 4. Comprobar que la sesión sigue siendo válida
        assertFalse(sesion.isInvalid());
        assertEquals(1L, sesion.getAttribute("usuarioId"));
    }

    // PS-17: Actualizar perfil con token CSRF inválido
    @Test
    void actualizarPerfilConTokenInvalido() throws Exception {

        // 1. Crear una sesión autenticada
        MockHttpSession sesion = crearSesion();

        // 2. Ejecutar la petición PUT con un token inválido
        mockMvc.perform(put("/api/usuarios/perfil")
                        .session(sesion)
                        .with(csrf().asHeader().useInvalidToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosActualizarPerfil()))
                .andExpect(status().isForbidden());

        // 3. Comprobar que no se llama al servicio
        verifyNoInteractions(usuarioService);

        // 4. Comprobar que la sesión sigue siendo válida
        assertFalse(sesion.isInvalid());
        assertEquals(1L, sesion.getAttribute("usuarioId"));
    }

    // PS-18: Actualizar perfil con token válido sin autenticación
    @Test
    void actualizarPerfilSinAutenticacionConTokenValido()
            throws Exception {

        // 1. Ejecutar la petición con token válido, pero sin autenticación
        mockMvc.perform(put("/api/usuarios/perfil")
                        .with(csrf().asHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosActualizarPerfil()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error")
                        .value("Debes iniciar sesión"));

        // 2. Comprobar que no se llama al servicio
        verifyNoInteractions(usuarioService);
    }

    // PS-19: Actualizar perfil con token válido y autenticación
    @Test
    void actualizarPerfilConTokenValidoYAutenticacion()
            throws Exception {

        // 1. Crear una sesión autenticada
        MockHttpSession sesion = crearSesion();

        // 2. Simular la respuesta del servicio
        when(usuarioService.actualizarPerfil(
                eq(1L),
                any(ActualizarPerfilRequest.class)))
                .thenReturn(datosPerfilActualizado());

        // 3. Ejecutar la petición PUT con token válido
        mockMvc.perform(put("/api/usuarios/perfil")
                        .session(sesion)
                        .with(csrf().asHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosActualizarPerfil()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre")
                        .value("Usuario Actualizado"))
                .andExpect(jsonPath("$.email")
                        .value("seguridad@example.com"))
                .andExpect(jsonPath("$.ciudad").value("Huelva"))
                .andExpect(jsonPath("$.fechaRegistro").exists())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        // 4. Verificar los datos enviados al servicio
        verify(usuarioService).actualizarPerfil(
                1L,
                new ActualizarPerfilRequest(
                        "Usuario Actualizado",
                        "Huelva"
                )
        );

        // 5. Comprobar que la sesión continúa activa
        assertFalse(sesion.isInvalid());
        assertEquals(1L, sesion.getAttribute("usuarioId"));
    }

    // PS-20: Consultar reseñas propias sin autenticación
    @Test
    void consultarResenasPropiasSinAutenticacion()
            throws Exception {

        // 1. Ejecutar la petición sin sesión autenticada
        mockMvc.perform(get("/api/resenas/mis-resenas"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error")
                        .value("Debes iniciar sesión"));

        // 2. Comprobar que no se llama al servicio
        verifyNoInteractions(resenaService);
    }

    // PS-21: Consultar reseñas propias con autenticación
    @Test
    void consultarResenasPropiasConAutenticacion()
            throws Exception {

        // 1. Preparar los datos de la reseña
        ResenaPropiaResponse resena =
                new ResenaPropiaResponse(
                        10L,
                        2L,
                        "El Rincón del Tapeo",
                        4,
                        "Muy buena experiencia",
                        LocalDateTime.of(2026, 12, 16, 18, 30)
                );

        // 2. Simular la respuesta del servicio
        when(resenaService.obtenerResenasPropias(1L))
                .thenReturn(List.of(resena));

        // 3. Ejecutar la petición autenticada
        mockMvc.perform(get("/api/resenas/mis-resenas")
                        .session(crearSesion()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(10))
                .andExpect(jsonPath("$[0].restauranteId").value(2))
                .andExpect(jsonPath("$[0].nombreRestaurante")
                        .value("El Rincón del Tapeo"))
                .andExpect(jsonPath("$[0].puntuacion").value(4))
                .andExpect(jsonPath("$[0].comentario")
                        .value("Muy buena experiencia"))
                .andExpect(jsonPath("$[0].fechaPublicacion").exists());

        // 4. Verificar la llamada al servicio
        verify(resenaService).obtenerResenasPropias(1L);
    }

    // PRUEBAS DE SEGURIDAD DEL SISTEMA DE ROLES

    private String datosRegistroConRol(String rolJson) {

        return """
                {
                    "nombre": "Usuario Seguridad",
                    "email": "seguridad@example.com",
                    "password": "Password123",
                    "rol": %s
                }
                """.formatted(rolJson);
    }

    // PS-22: Registro con rol USUARIO
    @Test
    void registrarUsuarioConRolUsuario() throws Exception {

        when(usuarioService.registrarUsuario(
                any(RegistroUsuarioRequest.class)))
                .thenReturn(1L);

        mockMvc.perform(post("/api/usuarios/registro")
                        .with(csrf().asHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosRegistroConRol("\"USUARIO\"")))
                .andExpect(status().isCreated());

        verify(usuarioService).registrarUsuario(
                argThat(datos -> datos.getRol() == RolUsuario.USUARIO)
        );
    }

    // PS-23: Registro con rol ESTABLECIMIENTO
    @Test
    void registrarUsuarioConRolEstablecimiento() throws Exception {

        when(usuarioService.registrarUsuario(
                any(RegistroUsuarioRequest.class)))
                .thenReturn(2L);

        mockMvc.perform(post("/api/usuarios/registro")
                        .with(csrf().asHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosRegistroConRol("\"ESTABLECIMIENTO\"")))
                .andExpect(status().isCreated());

        verify(usuarioService).registrarUsuario(
                argThat(datos ->
                        datos.getRol() == RolUsuario.ESTABLECIMIENTO)
        );
    }

    // PS-24: Rechazar el rol ADMIN
    @Test
    void registrarUsuarioConRolNoPermitido() throws Exception {

        mockMvc.perform(post("/api/usuarios/registro")
                        .with(csrf().asHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosRegistroConRol("\"ADMIN\"")))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(usuarioService);
    }

    // PS-25: Rechazar un rol nulo
    @Test
    void registrarUsuarioConRolNulo() throws Exception {

        when(usuarioService.registrarUsuario(
                any(RegistroUsuarioRequest.class)))
                .thenThrow(new IllegalArgumentException(
                        "El tipo de cuenta es obligatorio"));

        mockMvc.perform(post("/api/usuarios/registro")
                        .with(csrf().asHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosRegistroConRol("null")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("El tipo de cuenta es obligatorio"));

        verify(usuarioService).registrarUsuario(
                argThat(datos -> datos.getRol() == null)
        );
    }

    // PS-26: Rechazar un rol numérico
    @Test
    void registrarUsuarioConRolNumerico() throws Exception {

        mockMvc.perform(post("/api/usuarios/registro")
                        .with(csrf().asHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosRegistroConRol("1")))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(usuarioService);
    }

    // PS-27: Rechazar un rol numérico como texto
    @Test
    void registrarUsuarioConRolNumericoComoTexto()
            throws Exception {

        mockMvc.perform(post("/api/usuarios/registro")
                        .with(csrf().asHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosRegistroConRol("\"1\"")))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(usuarioService);
    }

    // PS-28: Impedir que un establecimiento publique reseñas
    @Test
    void publicarResenaComoEstablecimientoConTokenValido()
            throws Exception {

        MockHttpSession sesion = new MockHttpSession();
        sesion.setAttribute("usuarioId", 2L);

        when(usuarioService.obtenerRol(2L))
                .thenReturn(RolUsuario.ESTABLECIMIENTO);

        mockMvc.perform(post("/api/resenas")
                        .session(sesion)
                        .with(csrf().asHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosResena()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value(
                        "Solo los usuarios particulares pueden publicar reseñas"));

        verify(usuarioService).obtenerRol(2L);
        verifyNoInteractions(resenaService);
    }

    // PS-29: Bloquear una publicación con token CSRF inválido
    @Test
    void publicarResenaConTokenInvalido()
            throws Exception {

        mockMvc.perform(post("/api/resenas")
                        .session(crearSesion())
                        .with(csrf().asHeader().useInvalidToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosResena()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(usuarioService, resenaService);
    }

    // PS-30: Permitir la consulta pública de reseñas
    @Test
    void consultarResenasSinAutenticacion()
            throws Exception {

        when(resenaService.obtenerResenasRestaurante(1L))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/resenas/restaurante/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        verify(resenaService).obtenerResenasRestaurante(1L);
        verifyNoInteractions(usuarioService);
    }

    // PS-31: Recuperar el rol de una sesión comercial
    @Test
    void comprobarSesionComoEstablecimiento()
            throws Exception {

        MockHttpSession sesion = new MockHttpSession();
        sesion.setAttribute("usuarioId", 2L);

        when(usuarioService.obtenerRol(2L))
                .thenReturn(RolUsuario.ESTABLECIMIENTO);

        mockMvc.perform(get("/api/usuarios/sesion")
                        .session(sesion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.autenticado").value(true))
                .andExpect(jsonPath("$.usuarioId").value(2))
                .andExpect(jsonPath("$.rol").value("ESTABLECIMIENTO"));

        verify(usuarioService).obtenerRol(2L);
    }
    // PRUEBAS DE SEGURIDAD DEL CRUD DE RESTAURANTES

    // Datos JSON para crear y actualizar restaurantes
    private String datosRestaurante() {

        return """
                {
                    "nombre": "Restaurante de seguridad",
                    "ciudad": "Huelva",
                    "categoria": "Tapas",
                    "descripcion": "Descripción de prueba",
                    "direccion": "Calle de prueba, 10"
                }
                """;
    }

    // Respuesta simulada del servicio de restaurantes
    private RestauranteResponse respuestaRestaurante() {

        return new RestauranteResponse(
                4L,
                "Restaurante de seguridad",
                "Huelva",
                "Tapas",
                "Descripción de prueba",
                "Calle de prueba, 10"
        );
    }

    // Crear una sesión de prueba para un establecimiento
    private MockHttpSession crearSesionEstablecimiento() {

        MockHttpSession sesion = new MockHttpSession();

        sesion.setAttribute("usuarioId", 5L);

        return sesion;
    }

    @Test
    @DisplayName("PS-32 - Impedir consulta de restaurantes propios sin sesión")
    void consultarRestaurantesPropiosSinSesion() throws Exception {

        mockMvc.perform(get("/api/restaurantes/mis-restaurantes"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error")
                        .value("Debes iniciar sesión"));

        verifyNoInteractions(restauranteService);
    }

    @Test
    @DisplayName("PS-33 - Consultar restaurantes propios como establecimiento")
    void consultarRestaurantesPropiosComoEstablecimiento() throws Exception {

        when(restauranteService.obtenerRestaurantesPropios(5L))
                .thenReturn(List.of(respuestaRestaurante()));

        mockMvc.perform(get("/api/restaurantes/mis-restaurantes")
                        .session(crearSesionEstablecimiento()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(4))
                .andExpect(jsonPath("$[0].nombre")
                        .value("Restaurante de seguridad"))
                .andExpect(jsonPath("$[0].propietario").doesNotExist());

        verify(restauranteService)
                .obtenerRestaurantesPropios(5L);
    }

    @Test
    @DisplayName("PS-34 - Impedir consulta privada a usuarios particulares")
    void consultarRestaurantesPropiosComoUsuarioParticular() throws Exception {

        when(restauranteService.obtenerRestaurantesPropios(1L))
                .thenThrow(new AccessDeniedException(
                        "Solo los establecimientos pueden gestionar restaurantes"
                ));

        mockMvc.perform(get("/api/restaurantes/mis-restaurantes")
                        .session(crearSesion()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error")
                        .value("Solo los establecimientos pueden gestionar restaurantes"));

        verify(restauranteService)
                .obtenerRestaurantesPropios(1L);
    }

    @Test
    @DisplayName("PS-35 - Impedir creación de restaurante sin token CSRF")
    void crearRestauranteSinTokenCsrf() throws Exception {

        MockHttpSession sesion = crearSesionEstablecimiento();

        mockMvc.perform(post("/api/restaurantes")
                        .session(sesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosRestaurante()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(restauranteService);

        assertFalse(sesion.isInvalid());
        assertEquals(5L, sesion.getAttribute("usuarioId"));
    }

    @Test
    @DisplayName("PS-36 - Impedir creación con token CSRF inválido")
    void crearRestauranteConTokenInvalido() throws Exception {

        MockHttpSession sesion = crearSesionEstablecimiento();

        mockMvc.perform(post("/api/restaurantes")
                        .session(sesion)
                        .with(csrf().asHeader().useInvalidToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosRestaurante()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(restauranteService);

        assertFalse(sesion.isInvalid());
        assertEquals(5L, sesion.getAttribute("usuarioId"));
    }

    @Test
    @DisplayName("PS-37 - Crear restaurante con sesión y token CSRF válido")
    void crearRestauranteConTokenValido() throws Exception {

        MockHttpSession sesion = crearSesionEstablecimiento();

        when(restauranteService.crearRestaurante(
                any(RestauranteRequest.class), eq(5L)))
                .thenReturn(respuestaRestaurante());

        mockMvc.perform(post("/api/restaurantes")
                        .session(sesion)
                        .with(csrf().asHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosRestaurante()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.nombre")
                        .value("Restaurante de seguridad"))
                .andExpect(jsonPath("$.ciudad").value("Huelva"))
                .andExpect(jsonPath("$.categoria").value("Tapas"))
                .andExpect(jsonPath("$.propietario").doesNotExist());

        verify(restauranteService).crearRestaurante(
                new RestauranteRequest(
                        "Restaurante de seguridad",
                        "Huelva",
                        "Tapas",
                        "Descripción de prueba",
                        "Calle de prueba, 10"
                ),
                5L
        );

        assertFalse(sesion.isInvalid());
    }

    @Test
    @DisplayName("PS-38 - Impedir creación sin sesión aunque exista token válido")
    void crearRestauranteSinSesionConTokenValido() throws Exception {

        mockMvc.perform(post("/api/restaurantes")
                        .with(csrf().asHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosRestaurante()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error")
                        .value("Debes iniciar sesión"));

        verifyNoInteractions(restauranteService);
    }

    @Test
    @DisplayName("PS-39 - Impedir creación a usuario particular con token válido")
    void crearRestauranteComoUsuarioParticular() throws Exception {

        when(restauranteService.crearRestaurante(
                any(RestauranteRequest.class), eq(1L)))
                .thenThrow(new AccessDeniedException(
                        "Solo los establecimientos pueden gestionar restaurantes"
                ));

        mockMvc.perform(post("/api/restaurantes")
                        .session(crearSesion())
                        .with(csrf().asHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosRestaurante()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error")
                        .value("Solo los establecimientos pueden gestionar restaurantes"));

        verify(restauranteService).crearRestaurante(
                any(RestauranteRequest.class), eq(1L));
    }

    @Test
    @DisplayName("PS-40 - Impedir actualización sin token CSRF")
    void actualizarRestauranteSinTokenCsrf() throws Exception {

        MockHttpSession sesion = crearSesionEstablecimiento();

        mockMvc.perform(put("/api/restaurantes/4")
                        .session(sesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosRestaurante()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(restauranteService);

        assertFalse(sesion.isInvalid());
        assertEquals(5L, sesion.getAttribute("usuarioId"));
    }

    @Test
    @DisplayName("PS-41 - Impedir actualización con token CSRF inválido")
    void actualizarRestauranteConTokenInvalido() throws Exception {

        MockHttpSession sesion = crearSesionEstablecimiento();

        mockMvc.perform(put("/api/restaurantes/4")
                        .session(sesion)
                        .with(csrf().asHeader().useInvalidToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosRestaurante()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(restauranteService);

        assertFalse(sesion.isInvalid());
        assertEquals(5L, sesion.getAttribute("usuarioId"));
    }

    @Test
    @DisplayName("PS-42 - Actualizar restaurante con sesión y token válido")
    void actualizarRestauranteConTokenValido() throws Exception {

        MockHttpSession sesion = crearSesionEstablecimiento();

        when(restauranteService.actualizarRestaurante(
                eq(4L), any(RestauranteRequest.class), eq(5L)))
                .thenReturn(respuestaRestaurante());

        mockMvc.perform(put("/api/restaurantes/4")
                        .session(sesion)
                        .with(csrf().asHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosRestaurante()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.nombre")
                        .value("Restaurante de seguridad"))
                .andExpect(jsonPath("$.ciudad").value("Huelva"))
                .andExpect(jsonPath("$.categoria").value("Tapas"))
                .andExpect(jsonPath("$.propietario").doesNotExist());

        verify(restauranteService).actualizarRestaurante(
                4L,
                new RestauranteRequest(
                        "Restaurante de seguridad",
                        "Huelva",
                        "Tapas",
                        "Descripción de prueba",
                        "Calle de prueba, 10"
                ),
                5L
        );

        assertFalse(sesion.isInvalid());
        assertEquals(5L, sesion.getAttribute("usuarioId"));
    }

    @Test
    @DisplayName("PS-43 - Impedir actualización sin sesión con token válido")
    void actualizarRestauranteSinSesionConTokenValido() throws Exception {

        mockMvc.perform(put("/api/restaurantes/4")
                        .with(csrf().asHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosRestaurante()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error")
                        .value("Debes iniciar sesión"));

        verifyNoInteractions(restauranteService);
    }

    @Test
    @DisplayName("PS-44 - Impedir actualización a usuario particular")
    void actualizarRestauranteComoUsuarioParticular() throws Exception {

        when(restauranteService.actualizarRestaurante(
                eq(4L), any(RestauranteRequest.class), eq(1L)))
                .thenThrow(new AccessDeniedException(
                        "Solo los establecimientos pueden gestionar restaurantes"
                ));

        mockMvc.perform(put("/api/restaurantes/4")
                        .session(crearSesion())
                        .with(csrf().asHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosRestaurante()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error")
                        .value("Solo los establecimientos pueden gestionar restaurantes"));

        verify(restauranteService).actualizarRestaurante(
                eq(4L), any(RestauranteRequest.class), eq(1L));
    }

    @Test
    @DisplayName("PS-45 - Impedir actualización de restaurante ajeno con token válido")
    void actualizarRestauranteAjenoConTokenValido() throws Exception {

        when(restauranteService.actualizarRestaurante(
                eq(99L), any(RestauranteRequest.class), eq(5L)))
                .thenThrow(new AccessDeniedException(
                        "No tienes permisos para gestionar este restaurante"
                ));

        mockMvc.perform(put("/api/restaurantes/99")
                        .session(crearSesionEstablecimiento())
                        .with(csrf().asHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosRestaurante()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error")
                        .value("No tienes permisos para gestionar este restaurante"));

        verify(restauranteService).actualizarRestaurante(
                eq(99L), any(RestauranteRequest.class), eq(5L));
    }

    @Test
    @DisplayName("PS-46 - Impedir eliminación sin token CSRF")
    void eliminarRestauranteSinTokenCsrf() throws Exception {

        MockHttpSession sesion = crearSesionEstablecimiento();

        mockMvc.perform(delete("/api/restaurantes/4")
                        .session(sesion))
                .andExpect(status().isForbidden());

        verifyNoInteractions(restauranteService);

        assertFalse(sesion.isInvalid());
        assertEquals(5L, sesion.getAttribute("usuarioId"));
    }

    @Test
    @DisplayName("PS-47 - Impedir eliminación con token CSRF inválido")
    void eliminarRestauranteConTokenInvalido() throws Exception {

        MockHttpSession sesion = crearSesionEstablecimiento();

        mockMvc.perform(delete("/api/restaurantes/4")
                        .session(sesion)
                        .with(csrf().asHeader().useInvalidToken()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(restauranteService);

        assertFalse(sesion.isInvalid());
        assertEquals(5L, sesion.getAttribute("usuarioId"));
    }

    @Test
    @DisplayName("PS-48 - Eliminar restaurante con sesión y token válido")
    void eliminarRestauranteConTokenValido() throws Exception {

        MockHttpSession sesion = crearSesionEstablecimiento();

        mockMvc.perform(delete("/api/restaurantes/4")
                        .session(sesion)
                        .with(csrf().asHeader()))
                .andExpect(status().isNoContent());

        verify(restauranteService)
                .eliminarRestaurante(4L, 5L);

        assertFalse(sesion.isInvalid());
        assertEquals(5L, sesion.getAttribute("usuarioId"));
    }

    @Test
    @DisplayName("PS-49 - Impedir eliminación sin sesión con token válido")
    void eliminarRestauranteSinSesionConTokenValido() throws Exception {

        mockMvc.perform(delete("/api/restaurantes/4")
                        .with(csrf().asHeader()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error")
                        .value("Debes iniciar sesión"));

        verifyNoInteractions(restauranteService);
    }

    @Test
    @DisplayName("PS-50 - Impedir eliminación a usuario particular")
    void eliminarRestauranteComoUsuarioParticular() throws Exception {

        doThrow(new AccessDeniedException(
                "Solo los establecimientos pueden gestionar restaurantes"
        )).when(restauranteService)
                .eliminarRestaurante(4L, 1L);

        mockMvc.perform(delete("/api/restaurantes/4")
                        .session(crearSesion())
                        .with(csrf().asHeader()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error")
                        .value("Solo los establecimientos pueden gestionar restaurantes"));

        verify(restauranteService)
                .eliminarRestaurante(4L, 1L);
    }

    @Test
    @DisplayName("PS-51 - Impedir eliminación de restaurante ajeno con token válido")
    void eliminarRestauranteAjenoConTokenValido() throws Exception {

        doThrow(new AccessDeniedException(
                "No tienes permisos para gestionar este restaurante"
        )).when(restauranteService)
                .eliminarRestaurante(99L, 5L);

        mockMvc.perform(delete("/api/restaurantes/99")
                        .session(crearSesionEstablecimiento())
                        .with(csrf().asHeader()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error")
                        .value("No tienes permisos para gestionar este restaurante"));

        verify(restauranteService)
                .eliminarRestaurante(99L, 5L);
    }

    @Test
    @DisplayName("PS-52 - Impedir eliminación de restaurante con reseñas y token válido")
    void eliminarRestauranteConResenasYTokenValido() throws Exception {

        doThrow(new IllegalStateException(
                "No se puede eliminar un restaurante con reseñas asociadas"
        )).when(restauranteService)
                .eliminarRestaurante(4L, 5L);

        mockMvc.perform(delete("/api/restaurantes/4")
                        .session(crearSesionEstablecimiento())
                        .with(csrf().asHeader()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error")
                        .value("No se puede eliminar un restaurante con reseñas asociadas"));

        verify(restauranteService)
                .eliminarRestaurante(4L, 5L);
    }
}