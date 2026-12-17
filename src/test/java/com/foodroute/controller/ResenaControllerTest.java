package com.foodroute.controller;

import com.foodroute.dto.CrearResenaRequest;
import com.foodroute.dto.ResenaResponse;
import com.foodroute.service.ResenaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.foodroute.dto.ResenaPropiaResponse;

import com.foodroute.service.UsuarioService;

import com.foodroute.model.RolUsuario;
import org.springframework.security.access.AccessDeniedException;

import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
class ResenaControllerTest {

    @Mock
    private ResenaService resenaService;

    @Mock
    private UsuarioService usuarioService;

    private MockMvc mockMvc;

    @BeforeEach
    void configurar() {

        ResenaController controlador =
                new ResenaController(resenaService, usuarioService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controlador)
                .build();
    }

    // Método auxiliar para crear una sesión autenticada
    private MockHttpSession crearSesion() {

        MockHttpSession sesion = new MockHttpSession();

        sesion.setAttribute("usuarioId", 1L);

        return sesion;
    }

    // Método auxiliar para preparar los datos de una reseña
    private String datosResena() {

        return """
                {
                    "restauranteId": 1,
                    "puntuacion": 5,
                    "comentario": "Excelente restaurante"
                }
                """;
    }

    // PC-12: Publicación correcta
    @Test
    void publicarResenaCorrectamente() throws Exception {

        when(usuarioService.obtenerRol(1L))
                .thenReturn(RolUsuario.USUARIO);

        when(resenaService.crearResena(
                any(CrearResenaRequest.class), eq(1L)))
                .thenReturn(10L);

        mockMvc.perform(post("/api/resenas")
                        .session(crearSesion())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosResena()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.mensaje")
                        .value("Reseña publicada correctamente"))
                .andExpect(jsonPath("$.id").value(10));

        verify(resenaService).crearResena(
                any(CrearResenaRequest.class), eq(1L));
    }

    // PC-13: Publicación sin sesión
    @Test
    void publicarResenaSinSesion() throws Exception {

        mockMvc.perform(post("/api/resenas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosResena()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error")
                        .value("Debes iniciar sesión para publicar una reseña"));

        verifyNoInteractions(resenaService);
    }

    // PC-14: Publicación con sesión sin usuario
    @Test
    void publicarResenaConSesionSinUsuario() throws Exception {

        MockHttpSession sesion = new MockHttpSession();

        mockMvc.perform(post("/api/resenas")
                        .session(sesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosResena()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error")
                        .value("Debes iniciar sesión para publicar una reseña"));

        verifyNoInteractions(resenaService);
    }

    // PC-15: Puntuación inválida
    @Test
    void publicarResenaConPuntuacionInvalida() throws Exception {

        String datos = """
                {
                    "restauranteId": 1,
                    "puntuacion": 6,
                    "comentario": "Comentario de prueba"
                }
                """;
        when(usuarioService.obtenerRol(1L))
                .thenReturn(RolUsuario.USUARIO);

        when(resenaService.crearResena(
                any(CrearResenaRequest.class), eq(1L)))
                .thenThrow(new IllegalArgumentException(
                        "La puntuación debe estar entre 1 y 5"));

        mockMvc.perform(post("/api/resenas")
                        .session(crearSesion())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datos))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("La puntuación debe estar entre 1 y 5"));
    }

    // PC-16: Restaurante inexistente
    @Test
    void publicarResenaEnRestauranteInexistente() throws Exception {

        String datos = """
                {
                    "restauranteId": 999,
                    "puntuacion": 5,
                    "comentario": "Comentario de prueba"
                }
                """;
        when(usuarioService.obtenerRol(1L))
                .thenReturn(RolUsuario.USUARIO);

        when(resenaService.crearResena(
                any(CrearResenaRequest.class), eq(1L)))
                .thenThrow(new IllegalArgumentException(
                        "El restaurante no existe"));

        mockMvc.perform(post("/api/resenas")
                        .session(crearSesion())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datos))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("El restaurante no existe"));
    }

    // PC-17: Comentario demasiado largo
    @Test
    void publicarResenaConComentarioDemasiadoLargo()
            throws Exception {

        String datos = """
                {
                    "restauranteId": 1,
                    "puntuacion": 5,
                    "comentario": "%s"
                }
                """.formatted("a".repeat(1001));
        when(usuarioService.obtenerRol(1L))
                .thenReturn(RolUsuario.USUARIO);

        when(resenaService.crearResena(
                any(CrearResenaRequest.class), eq(1L)))
                .thenThrow(new IllegalArgumentException(
                        "El comentario no puede superar 1000 caracteres"));

        mockMvc.perform(post("/api/resenas")
                        .session(crearSesion())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datos))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("El comentario no puede superar 1000 caracteres"));
    }

    // PC-18: Obtener el usuario desde la sesión
    @Test
    void publicarResenaUtilizandoUsuarioDeSesion() throws Exception {

        MockHttpSession sesion = new MockHttpSession();

        sesion.setAttribute("usuarioId", 25L);

        when(usuarioService.obtenerRol(25L))
                .thenReturn(RolUsuario.USUARIO);

        when(resenaService.crearResena(
                any(CrearResenaRequest.class), eq(25L)))
                .thenReturn(10L);

        mockMvc.perform(post("/api/resenas")
                        .session(sesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosResena()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10));

        ArgumentCaptor<CrearResenaRequest> captor =
                ArgumentCaptor.forClass(CrearResenaRequest.class);

        verify(resenaService).crearResena(
                captor.capture(), eq(25L));

        CrearResenaRequest datosCapturados = captor.getValue();

        assertEquals(1L, datosCapturados.getRestauranteId());
        assertEquals(5, datosCapturados.getPuntuacion());
        assertEquals("Excelente restaurante",
                datosCapturados.getComentario());
    }

    // PC-19: Consulta correcta de reseñas
    @Test
    void consultarResenasCorrectamente() throws Exception {

        LocalDateTime fecha = LocalDateTime.of(
                2026, 12, 16, 17, 0);

        ResenaResponse resena = new ResenaResponse(
                10L,
                "Usuario Test",
                1L,
                5,
                "Excelente restaurante",
                fecha
        );

        when(resenaService.obtenerResenasRestaurante(1L))
                .thenReturn(List.of(resena));

        mockMvc.perform(get("/api/resenas/restaurante/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(10))
                .andExpect(jsonPath("$[0].usuario")
                        .value("Usuario Test"))
                .andExpect(jsonPath("$[0].restauranteId").value(1))
                .andExpect(jsonPath("$[0].puntuacion").value(5))
                .andExpect(jsonPath("$[0].comentario")
                        .value("Excelente restaurante"))
                .andExpect(jsonPath("$[0].fechaPublicacion").exists());

        verify(resenaService).obtenerResenasRestaurante(1L);
    }

    // PC-20: Restaurante sin reseñas
    @Test
    void consultarRestauranteSinResenas() throws Exception {

        when(resenaService.obtenerResenasRestaurante(1L))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/resenas/restaurante/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        verify(resenaService).obtenerResenasRestaurante(1L);
    }

    // PC-21: Restaurante inexistente
    @Test
    void consultarResenasDeRestauranteInexistente()
            throws Exception {

        when(resenaService.obtenerResenasRestaurante(999L))
                .thenThrow(new IllegalArgumentException(
                        "El restaurante no existe"));

        mockMvc.perform(get("/api/resenas/restaurante/999"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("El restaurante no existe"));

        verify(resenaService).obtenerResenasRestaurante(999L);
    }

    // PC-22: Identificador de restaurante no numérico
    @Test
    void consultarResenasConIdentificadorInvalido()
            throws Exception {

        mockMvc.perform(get("/api/resenas/restaurante/abc"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(resenaService);
    }
    // PRUEBAS DEL MÓDULO DE RESEÑAS PROPIAS

    // RC-01: Consultar reseñas propias autenticado
    @Test
    void consultarResenasPropiasCorrectamente() throws Exception {

        // 1. Preparar la fecha de publicación
        LocalDateTime fecha = LocalDateTime.of(
                2026, 12, 16, 18, 30);

        // 2. Preparar los datos de la reseña
        ResenaPropiaResponse resena =
                new ResenaPropiaResponse(
                        10L,
                        2L,
                        "El Rincón del Tapeo",
                        4,
                        "Muy buena experiencia",
                        fecha
                );

        // 3. Simular la respuesta del servicio
        when(resenaService.obtenerResenasPropias(1L))
                .thenReturn(List.of(resena));

        // 4. Ejecutar la petición GET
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

        // 5. Verificar la llamada al servicio
        verify(resenaService).obtenerResenasPropias(1L);
    }

    // RC-02: Consultar reseñas propias sin sesión
    @Test
    void consultarResenasPropiasSinSesion() throws Exception {

        // 1. Ejecutar la petición sin sesión
        mockMvc.perform(get("/api/resenas/mis-resenas"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error")
                        .value("Debes iniciar sesión"));

        // 2. Comprobar que no se llama al servicio
        verifyNoInteractions(resenaService);
    }

    // RC-03: Consultar reseñas propias con sesión sin usuario
    @Test
    void consultarResenasPropiasSinUsuarioId() throws Exception {

        // 1. Crear una sesión sin identificador de usuario
        MockHttpSession sesion = new MockHttpSession();

        // 2. Ejecutar la petición
        mockMvc.perform(get("/api/resenas/mis-resenas")
                        .session(sesion))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error")
                        .value("Debes iniciar sesión"));

        // 3. Comprobar que no se llama al servicio
        verifyNoInteractions(resenaService);
    }

    // RC-04: Consultar un usuario sin reseñas
    @Test
    void consultarResenasPropiasDeUsuarioSinResenas() throws Exception {

        // 1. Simular que el usuario no tiene reseñas
        when(resenaService.obtenerResenasPropias(1L))
                .thenReturn(List.of());

        // 2. Ejecutar la petición y comprobar la respuesta
        mockMvc.perform(get("/api/resenas/mis-resenas")
                        .session(crearSesion()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        // 3. Verificar la llamada al servicio
        verify(resenaService).obtenerResenasPropias(1L);
    }

    // RC-05: Consultar reseñas propias de usuario inexistente
    @Test
    void consultarResenasPropiasDeUsuarioInexistente() throws Exception {

        // 1. Simular que el usuario no existe
        when(resenaService.obtenerResenasPropias(1L))
                .thenThrow(new IllegalArgumentException(
                        "El usuario no existe"));

        // 2. Ejecutar la petición y comprobar la respuesta
        mockMvc.perform(get("/api/resenas/mis-resenas")
                        .session(crearSesion()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("El usuario no existe"));

        // 3. Verificar la llamada al servicio
        verify(resenaService).obtenerResenasPropias(1L);
    }

    // PRUEBAS DE AUTORIZACIÓN DE ROLES

    @Test
    void publicarResenaComoEstablecimiento() throws Exception {

        MockHttpSession sesion = new MockHttpSession();
        sesion.setAttribute("usuarioId", 2L);

        when(usuarioService.obtenerRol(2L))
                .thenReturn(RolUsuario.ESTABLECIMIENTO);

        mockMvc.perform(post("/api/resenas")
                        .session(sesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosResena()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value(
                        "Solo los usuarios particulares pueden publicar reseñas"));

        verify(usuarioService).obtenerRol(2L);

        verifyNoInteractions(resenaService);
    }

    @Test
    void publicarResenaConRolNulo() throws Exception {

        when(usuarioService.obtenerRol(1L))
                .thenReturn(null);

        mockMvc.perform(post("/api/resenas")
                        .session(crearSesion())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosResena()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value(
                        "Solo los usuarios particulares pueden publicar reseñas"));

        verify(usuarioService).obtenerRol(1L);

        verifyNoInteractions(resenaService);
    }

    @Test
    void publicarResenaConUsuarioInexistente() throws Exception {

        MockHttpSession sesion = crearSesion();

        when(usuarioService.obtenerRol(1L))
                .thenThrow(new IllegalArgumentException(
                        "El usuario no existe"));

        mockMvc.perform(post("/api/resenas")
                        .session(sesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosResena()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error")
                        .value("La sesión ya no es válida"));

        assertTrue(sesion.isInvalid());

        verify(usuarioService).obtenerRol(1L);

        verifyNoInteractions(resenaService);
    }

    @Test
    void publicarResenaConAccesoDenegadoPorServicio()
            throws Exception {

        when(usuarioService.obtenerRol(1L))
                .thenReturn(RolUsuario.USUARIO);

        when(resenaService.crearResena(
                any(CrearResenaRequest.class), eq(1L)))
                .thenThrow(new AccessDeniedException(
                        "Solo los usuarios particulares pueden publicar reseñas"));

        mockMvc.perform(post("/api/resenas")
                        .session(crearSesion())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosResena()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value(
                        "Solo los usuarios particulares pueden publicar reseñas"));

        verify(usuarioService).obtenerRol(1L);

        verify(resenaService).crearResena(
                any(CrearResenaRequest.class), eq(1L));
    }
}