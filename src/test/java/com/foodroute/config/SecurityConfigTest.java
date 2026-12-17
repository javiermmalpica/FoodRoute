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
}