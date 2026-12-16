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

        verify(usuarioService)
                .registrarUsuario(any(RegistroUsuarioRequest.class));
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

        mockMvc.perform(post("/api/usuarios/login")
                        .with(csrf().asHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosLogin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuarioId").value(1))
                .andExpect(request()
                        .sessionAttribute("usuarioId", 1L));

        verify(usuarioService)
                .comprobarCredenciales(any(LoginUsuarioRequest.class));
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
}