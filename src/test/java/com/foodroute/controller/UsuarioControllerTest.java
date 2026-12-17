package com.foodroute.controller;

import com.foodroute.dto.LoginUsuarioRequest;
import com.foodroute.dto.RegistroUsuarioRequest;
import com.foodroute.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.foodroute.dto.PerfilUsuarioResponse;
import com.foodroute.dto.ActualizarPerfilRequest;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import com.foodroute.model.RolUsuario;

@ExtendWith(MockitoExtension.class)
class UsuarioControllerTest {

    @Mock
    private UsuarioService usuarioService;

    private MockMvc mockMvc;

    @BeforeEach
    void configurar() {

        UsuarioController controlador =
                new UsuarioController(usuarioService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controlador)
                .build();
    }

    // Método auxiliar para generar los datos de registro
    private String datosRegistro() {
        return """
                {
                    "nombre": "Usuario Test",
                    "email": "test@example.com",
                    "password": "Password123"
                }
                """;
    }

    // Método auxiliar para generar las credenciales
    private String datosLogin() {
        return """
                {
                    "email": "test@example.com",
                    "password": "Password123"
                }
                """;
    }

    // PC-01: Registro correcto
    @Test
    void registrarUsuarioCorrectamente() throws Exception {

        when(usuarioService.registrarUsuario(
                any(RegistroUsuarioRequest.class)))
                .thenReturn(1L);

        mockMvc.perform(post("/api/usuarios/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosRegistro()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.mensaje")
                        .value("Usuario registrado correctamente"))
                .andExpect(jsonPath("$.id").value(1));

        verify(usuarioService)
                .registrarUsuario(any(RegistroUsuarioRequest.class));
    }

    // PC-02: Registro con correo duplicado
    @Test
    void registrarUsuarioConCorreoDuplicado() throws Exception {

        when(usuarioService.registrarUsuario(
                any(RegistroUsuarioRequest.class)))
                .thenThrow(new IllegalArgumentException(
                        "El correo electrónico ya está registrado"));

        mockMvc.perform(post("/api/usuarios/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosRegistro()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("El correo electrónico ya está registrado"));
    }

    // PC-03: Registro con datos inválidos
    @Test
    void registrarUsuarioConDatosInvalidos() throws Exception {

        String datos = """
                {
                    "nombre": "",
                    "email": "test@example.com",
                    "password": "Password123"
                }
                """;

        when(usuarioService.registrarUsuario(
                any(RegistroUsuarioRequest.class)))
                .thenThrow(new IllegalArgumentException(
                        "El nombre debe tener entre 1 y 100 caracteres"));

        mockMvc.perform(post("/api/usuarios/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datos))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("El nombre debe tener entre 1 y 100 caracteres"));
    }

    // PC-04: Inicio de sesión correcto
    @Test
    void iniciarSesionCorrectamente() throws Exception {

        when(usuarioService.comprobarCredenciales(
                any(LoginUsuarioRequest.class)))
                .thenReturn(1L);

        when(usuarioService.obtenerRol(1L))
                .thenReturn(RolUsuario.USUARIO);

        MvcResult resultado = mockMvc.perform(
                        post("/api/usuarios/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(datosLogin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje")
                        .value("Inicio de sesión correcto"))
                .andExpect(jsonPath("$.usuarioId").value(1))
                .andExpect(jsonPath("$.rol").value("USUARIO"))
                .andReturn();

        HttpSession sesion =
                resultado.getRequest().getSession(false);

        assertNotNull(sesion);
        assertEquals(1L, sesion.getAttribute("usuarioId"));

        verify(usuarioService).obtenerRol(1L);
    }

    // PC-05: Credenciales incorrectas
    @Test
    void iniciarSesionConCredencialesIncorrectas() throws Exception {

        when(usuarioService.comprobarCredenciales(
                any(LoginUsuarioRequest.class)))
                .thenThrow(new IllegalArgumentException(
                        "Correo o contraseña incorrectos"));

        MvcResult resultado = mockMvc.perform(
                        post("/api/usuarios/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(datosLogin()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error")
                        .value("Correo o contraseña incorrectos"))
                .andReturn();

        assertNull(resultado.getRequest().getSession(false));
    }

    // PC-06: Inicio de sesión con una sesión anterior
    @Test
    void iniciarSesionInvalidandoSesionAnterior() throws Exception {

        MockHttpSession sesionAnterior = new MockHttpSession();

        sesionAnterior.setAttribute("usuarioId", 99L);

        String idAnterior = sesionAnterior.getId();

        when(usuarioService.comprobarCredenciales(
                any(LoginUsuarioRequest.class)))
                .thenReturn(1L);

        when(usuarioService.obtenerRol(1L))
                .thenReturn(RolUsuario.USUARIO);

        MvcResult resultado = mockMvc.perform(
                        post("/api/usuarios/login")
                                .session(sesionAnterior)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(datosLogin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuarioId").value(1))
                .andExpect(jsonPath("$.rol").value("USUARIO"))
                .andReturn();

        HttpSession sesionNueva =
                resultado.getRequest().getSession(false);

        assertTrue(sesionAnterior.isInvalid());
        assertNotNull(sesionNueva);

        assertNotEquals(idAnterior, sesionNueva.getId());

        assertEquals(1L,
                sesionNueva.getAttribute("usuarioId"));

        verify(usuarioService).obtenerRol(1L);
    }

    // PC-07: Cierre de sesión autenticada
    @Test
    void cerrarSesionAutenticada() throws Exception {

        MockHttpSession sesion = new MockHttpSession();

        sesion.setAttribute("usuarioId", 1L);

        mockMvc.perform(post("/api/usuarios/logout")
                        .session(sesion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje")
                        .value("Sesión cerrada correctamente"));

        assertTrue(sesion.isInvalid());

        verifyNoInteractions(usuarioService);
    }

    // PC-08: Cierre de sesión sin autenticación
    @Test
    void cerrarSesionSinAutenticacion() throws Exception {

        mockMvc.perform(post("/api/usuarios/logout"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje")
                        .value("Sesión cerrada correctamente"));

        verifyNoInteractions(usuarioService);
    }

    // PC-09: Consultar una sesión válida
    @Test
    void comprobarSesionAutenticada() throws Exception {

        MockHttpSession sesion = new MockHttpSession();

        sesion.setAttribute("usuarioId", 1L);

        when(usuarioService.obtenerRol(1L))
                .thenReturn(RolUsuario.USUARIO);

        mockMvc.perform(get("/api/usuarios/sesion")
                        .session(sesion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.autenticado").value(true))
                .andExpect(jsonPath("$.usuarioId").value(1))
                .andExpect(jsonPath("$.rol").value("USUARIO"));

        verify(usuarioService).obtenerRol(1L);
    }

    // PC-10: Consultar sin sesión
    @Test
    void comprobarSesionSinAutenticacion() throws Exception {

        mockMvc.perform(get("/api/usuarios/sesion"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.autenticado").value(false));

        verifyNoInteractions(usuarioService);
    }

    // PC-11: Consultar sesión sin identificador de usuario
    @Test
    void comprobarSesionSinUsuarioId() throws Exception {

        MockHttpSession sesion = new MockHttpSession();

        mockMvc.perform(get("/api/usuarios/sesion")
                        .session(sesion))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.autenticado").value(false));

        verifyNoInteractions(usuarioService);
    }

    // MÉTODOS AUXILIARES DEL MÓDULO DE PERFILES

    private MockHttpSession crearSesionPerfil() {

        MockHttpSession sesion = new MockHttpSession();

        sesion.setAttribute("usuarioId", 1L);

        return sesion;
    }

    private PerfilUsuarioResponse datosPerfil() {

        return new PerfilUsuarioResponse(
                1L,
                "Usuario Test",
                "test@example.com",
                "Sevilla",
                LocalDateTime.of(2026, 12, 16, 10, 0)
        );
    }

    private String datosActualizarPerfil() {

        return """
                {
                    "nombre": "Usuario Actualizado",
                    "ciudad": "Huelva"
                }
                """;
    }

    // PC-12: Consultar perfil autenticado
    @Test
    void obtenerPerfilAutenticado() throws Exception {

        // 1. Preparar la sesión autenticada
        MockHttpSession sesion = crearSesionPerfil();

        // 2. Simular la respuesta del servicio
        when(usuarioService.obtenerPerfil(1L))
                .thenReturn(datosPerfil());

        // 3. Ejecutar la petición GET y comprobar la respuesta
        mockMvc.perform(get("/api/usuarios/perfil")
                        .session(sesion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Usuario Test"))
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.ciudad").value("Sevilla"))
                .andExpect(jsonPath("$.fechaRegistro").exists())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        // 4. Verificar la llamada al servicio
        verify(usuarioService).obtenerPerfil(1L);
    }

    // PC-13: Consultar perfil sin sesión
    @Test
    void obtenerPerfilSinSesion() throws Exception {

        // 1. Realizar la petición sin una sesión autenticada
        mockMvc.perform(get("/api/usuarios/perfil"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error")
                        .value("Debes iniciar sesión"));

        // 2. Comprobar que no se llama al servicio
        verifyNoInteractions(usuarioService);
    }

    // PC-14: Consultar perfil con sesión sin usuarioId
    @Test
    void obtenerPerfilSinUsuarioId() throws Exception {

        // 1. Crear una sesión sin identificador de usuario
        MockHttpSession sesion = new MockHttpSession();

        // 2. Realizar la petición y comprobar la respuesta
        mockMvc.perform(get("/api/usuarios/perfil")
                        .session(sesion))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error")
                        .value("Debes iniciar sesión"));

        // 3. Comprobar que no se llama al servicio
        verifyNoInteractions(usuarioService);
    }

    // PC-15: Consultar perfil de usuario inexistente
    @Test
    void obtenerPerfilUsuarioInexistente() throws Exception {

        // 1. Preparar la sesión autenticada
        MockHttpSession sesion = crearSesionPerfil();

        // 2. Simular que el usuario no existe
        when(usuarioService.obtenerPerfil(1L))
                .thenThrow(new IllegalArgumentException(
                        "El usuario no existe"));

        // 3. Ejecutar la petición y comprobar la respuesta
        mockMvc.perform(get("/api/usuarios/perfil")
                        .session(sesion))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("El usuario no existe"));

        // 4. Verificar la llamada al servicio
        verify(usuarioService).obtenerPerfil(1L);
    }

    // PC-16: Actualizar perfil correctamente
    @Test
    void actualizarPerfilCorrectamente() throws Exception {

        // 1. Preparar la sesión autenticada
        MockHttpSession sesion = crearSesionPerfil();

        // 2. Preparar los datos actualizados
        PerfilUsuarioResponse perfilActualizado =
                new PerfilUsuarioResponse(
                        1L,
                        "Usuario Actualizado",
                        "test@example.com",
                        "Huelva",
                        LocalDateTime.of(2026, 12, 16, 10, 0)
                );

        // 3. Simular la respuesta del servicio
        when(usuarioService.actualizarPerfil(
                eq(1L),
                any(ActualizarPerfilRequest.class)))
                .thenReturn(perfilActualizado);

        // 4. Ejecutar la petición PUT
        mockMvc.perform(put("/api/usuarios/perfil")
                        .session(sesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosActualizarPerfil()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre")
                        .value("Usuario Actualizado"))
                .andExpect(jsonPath("$.email")
                        .value("test@example.com"))
                .andExpect(jsonPath("$.ciudad").value("Huelva"))
                .andExpect(jsonPath("$.fechaRegistro").exists())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        // 5. Verificar los datos enviados al servicio
        verify(usuarioService).actualizarPerfil(
                1L,
                new ActualizarPerfilRequest(
                        "Usuario Actualizado",
                        "Huelva"
                )
        );
    }

    // PC-17: Actualizar perfil sin sesión
    @Test
    void actualizarPerfilSinSesion() throws Exception {

        mockMvc.perform(put("/api/usuarios/perfil")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosActualizarPerfil()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error")
                        .value("Debes iniciar sesión"));

        verifyNoInteractions(usuarioService);
    }

    // PC-18: Actualizar perfil con sesión sin usuarioId
    @Test
    void actualizarPerfilSinUsuarioId() throws Exception {

        // Crear una sesión sin identificador de usuario
        MockHttpSession sesion = new MockHttpSession();

        mockMvc.perform(put("/api/usuarios/perfil")
                        .session(sesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datosActualizarPerfil()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error")
                        .value("Debes iniciar sesión"));

        verifyNoInteractions(usuarioService);
    }

    // PC-19: Actualizar perfil con datos inválidos
    @Test
    void actualizarPerfilConDatosInvalidos() throws Exception {

        // 1. Preparar la sesión autenticada
        MockHttpSession sesion = crearSesionPerfil();

        // 2. Preparar los datos incorrectos
        String datos = """
                {
                    "nombre": "",
                    "ciudad": "Sevilla"
                }
                """;

        // 3. Simular el error de validación del servicio
        when(usuarioService.actualizarPerfil(
                eq(1L),
                any(ActualizarPerfilRequest.class)))
                .thenThrow(new IllegalArgumentException(
                        "El nombre debe tener entre 1 y 100 caracteres"));

        // 4. Ejecutar la petición y comprobar la respuesta
        mockMvc.perform(put("/api/usuarios/perfil")
                        .session(sesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datos))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("El nombre debe tener entre 1 y 100 caracteres"));

        // 5. Verificar los datos enviados al servicio
        verify(usuarioService).actualizarPerfil(
                1L,
                new ActualizarPerfilRequest("", "Sevilla")
        );
    }

    // PRUEBAS DEL SISTEMA DE ROLES

    // PC-20: Registro de una cuenta comercial
    @Test
    void registrarEstablecimientoCorrectamente() throws Exception {

        String datos = """
                {
                    "nombre": "Establecimiento Test",
                    "email": "establecimiento@example.com",
                    "password": "Password123",
                    "rol": "ESTABLECIMIENTO"
                }
                """;

        when(usuarioService.registrarUsuario(
                any(RegistroUsuarioRequest.class)))
                .thenReturn(2L);

        mockMvc.perform(post("/api/usuarios/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datos))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.mensaje")
                        .value("Usuario registrado correctamente"))
                .andExpect(jsonPath("$.id").value(2));

        verify(usuarioService).registrarUsuario(
                argThat(request ->
                        request.getRol() == RolUsuario.ESTABLECIMIENTO)
        );
    }

    // PC-21: Inicio de sesión como establecimiento
    @Test
    void iniciarSesionComoEstablecimiento() throws Exception {

        when(usuarioService.comprobarCredenciales(
                any(LoginUsuarioRequest.class)))
                .thenReturn(2L);

        when(usuarioService.obtenerRol(2L))
                .thenReturn(RolUsuario.ESTABLECIMIENTO);

        MvcResult resultado = mockMvc.perform(
                        post("/api/usuarios/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(datosLogin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje")
                        .value("Inicio de sesión correcto"))
                .andExpect(jsonPath("$.usuarioId").value(2))
                .andExpect(jsonPath("$.rol")
                        .value("ESTABLECIMIENTO"))
                .andReturn();

        HttpSession sesion =
                resultado.getRequest().getSession(false);

        assertNotNull(sesion);
        assertEquals(2L, sesion.getAttribute("usuarioId"));

        verify(usuarioService).obtenerRol(2L);
    }

    // PC-22: Consultar una sesión de establecimiento
    @Test
    void comprobarSesionEstablecimiento() throws Exception {

        MockHttpSession sesion = new MockHttpSession();

        sesion.setAttribute("usuarioId", 2L);

        when(usuarioService.obtenerRol(2L))
                .thenReturn(RolUsuario.ESTABLECIMIENTO);

        mockMvc.perform(get("/api/usuarios/sesion")
                        .session(sesion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.autenticado").value(true))
                .andExpect(jsonPath("$.usuarioId").value(2))
                .andExpect(jsonPath("$.rol")
                        .value("ESTABLECIMIENTO"));

        verify(usuarioService).obtenerRol(2L);
    }

    // PC-23: Invalidar la sesión de un usuario inexistente
    @Test
    void comprobarSesionUsuarioInexistente() throws Exception {

        MockHttpSession sesion = new MockHttpSession();

        sesion.setAttribute("usuarioId", 999L);

        when(usuarioService.obtenerRol(999L))
                .thenThrow(new IllegalArgumentException(
                        "El usuario no existe"));

        mockMvc.perform(get("/api/usuarios/sesion")
                        .session(sesion))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.autenticado").value(false))
                .andExpect(jsonPath("$.rol").doesNotExist());

        assertTrue(sesion.isInvalid());

        verify(usuarioService).obtenerRol(999L);
    }
}