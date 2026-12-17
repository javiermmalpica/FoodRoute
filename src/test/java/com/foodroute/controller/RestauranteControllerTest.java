package com.foodroute.controller;

import com.foodroute.model.Restaurante;
import com.foodroute.repository.RestauranteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.foodroute.service.RestauranteService;

import com.foodroute.dto.RestauranteRequest;
import com.foodroute.dto.RestauranteResponse;

import org.junit.jupiter.api.DisplayName;

import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.access.AccessDeniedException;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.doThrow;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;


@ExtendWith(MockitoExtension.class)
class RestauranteControllerTest {

    @Mock
    private RestauranteRepository restauranteRepository;

    @Mock
    private RestauranteService restauranteService;

    private MockMvc mockMvc;

    @BeforeEach
    void configurar() {

        RestauranteController controlador =
                new RestauranteController(
                        restauranteRepository,
                        restauranteService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controlador)
                .build();
    }

    // Método auxiliar para crear restaurantes de prueba
    private Restaurante crearRestaurante(
            String nombre, String ciudad, String categoria) {

        Restaurante restaurante = new Restaurante();

        restaurante.setNombre(nombre);
        restaurante.setCiudad(ciudad);
        restaurante.setCategoria(categoria);

        return restaurante;
    }

    // Método auxiliar para simular una sesión autenticada
    private MockHttpSession crearSesion(Long usuarioId) {

        MockHttpSession sesion = new MockHttpSession();

        sesion.setAttribute("usuarioId", usuarioId);

        return sesion;
    }

    // PC-23: Consultar restaurantes existentes
    @Test
    void obtenerRestaurantesCorrectamente() throws Exception {

        Restaurante restaurante1 = crearRestaurante(
                "La Pizza de Sevilla",
                "Sevilla",
                "Pizzería"
        );

        Restaurante restaurante2 = crearRestaurante(
                "Burger House",
                "Sevilla",
                "Hamburguesería"
        );

        when(restauranteRepository.findAll())
                .thenReturn(List.of(restaurante1, restaurante2));

        mockMvc.perform(get("/api/restaurantes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nombre")
                        .value("La Pizza de Sevilla"))
                .andExpect(jsonPath("$[1].nombre")
                        .value("Burger House"));

        verify(restauranteRepository).findAll();
    }

    // PC-24: Consultar un catálogo vacío
    @Test
    void obtenerRestaurantesSinResultados() throws Exception {

        when(restauranteRepository.findAll())
                .thenReturn(List.of());

        mockMvc.perform(get("/api/restaurantes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        verify(restauranteRepository).findAll();
    }

    // PC-25: Comprobar los campos del restaurante
    @Test
    void obtenerRestauranteConDatosCorrectos() throws Exception {

        Restaurante restaurante = crearRestaurante(
                "El Rincón del Tapeo",
                "Huelva",
                "Tapas"
        );

        restaurante.setDescripcion(
                "Restaurante especializado en tapas");

        restaurante.setDireccion("Calle de prueba, 10");

        when(restauranteRepository.findAll())
                .thenReturn(List.of(restaurante));

        mockMvc.perform(get("/api/restaurantes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nombre")
                        .value("El Rincón del Tapeo"))
                .andExpect(jsonPath("$[0].ciudad")
                        .value("Huelva"))
                .andExpect(jsonPath("$[0].categoria")
                        .value("Tapas"))
                .andExpect(jsonPath("$[0].descripcion")
                        .value("Restaurante especializado en tapas"))
                .andExpect(jsonPath("$[0].direccion")
                        .value("Calle de prueba, 10"));

        verify(restauranteRepository).findAll();
    }

    // PC-26: Consultar restaurantes sin autenticación
    @Test
    void obtenerRestaurantesSinAutenticacion() throws Exception {

        Restaurante restaurante = crearRestaurante(
                "Burger House",
                "Sevilla",
                "Hamburguesería"
        );

        when(restauranteRepository.findAll())
                .thenReturn(List.of(restaurante));

        mockMvc.perform(get("/api/restaurantes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nombre")
                        .value("Burger House"));

        verify(restauranteRepository).findAll();
    }

    @Test
    @DisplayName("PC-27 - Consultar restaurantes propios correctamente")
    void consultarRestaurantesPropiosCorrectamente() throws Exception {

        MockHttpSession sesion = crearSesion(5L);

        RestauranteResponse restaurante = new RestauranteResponse(
                4L,
                "La Terraza Gourmet",
                "Sevilla",
                "Alta cocina",
                "Descripción de prueba",
                "Calle de prueba, 25"
        );

        when(restauranteService.obtenerRestaurantesPropios(5L))
                .thenReturn(List.of(restaurante));

        mockMvc.perform(get("/api/restaurantes/mis-restaurantes")
                        .session(sesion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(4))
                .andExpect(jsonPath("$[0].nombre")
                        .value("La Terraza Gourmet"))
                .andExpect(jsonPath("$[0].ciudad")
                        .value("Sevilla"))
                .andExpect(jsonPath("$[0].categoria")
                        .value("Alta cocina"))
                .andExpect(jsonPath("$[0].descripcion")
                        .value("Descripción de prueba"))
                .andExpect(jsonPath("$[0].direccion")
                        .value("Calle de prueba, 25"))
                .andExpect(jsonPath("$[0].propietario").doesNotExist());

        verify(restauranteService)
                .obtenerRestaurantesPropios(5L);
    }

    @Test
    @DisplayName("PC-28 - Consultar restaurantes propios sin resultados")
    void consultarRestaurantesPropiosSinResultados() throws Exception {

        MockHttpSession sesion = crearSesion(5L);

        when(restauranteService.obtenerRestaurantesPropios(5L))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/restaurantes/mis-restaurantes")
                        .session(sesion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        verify(restauranteService)
                .obtenerRestaurantesPropios(5L);
    }

    @Test
    @DisplayName("PC-29 - Impedir consulta privada sin sesión")
    void impedirConsultaPrivadaSinSesion() throws Exception {

        mockMvc.perform(get("/api/restaurantes/mis-restaurantes"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error")
                        .value("Debes iniciar sesión"));

        verifyNoInteractions(restauranteService);
    }

    @Test
    @DisplayName("PC-30 - Impedir consulta con sesión sin usuario")
    void impedirConsultaSesionSinUsuario() throws Exception {

        MockHttpSession sesion = new MockHttpSession();

        mockMvc.perform(get("/api/restaurantes/mis-restaurantes")
                        .session(sesion))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error")
                        .value("Debes iniciar sesión"));

        verifyNoInteractions(restauranteService);
    }

    @Test
    @DisplayName("PC-31 - Impedir consulta privada a usuario particular")
    void impedirConsultaPrivadaUsuarioParticular() throws Exception {

        MockHttpSession sesion = crearSesion(1L);

        when(restauranteService.obtenerRestaurantesPropios(1L))
                .thenThrow(new AccessDeniedException(
                        "Solo los establecimientos pueden gestionar restaurantes"
                ));

        mockMvc.perform(get("/api/restaurantes/mis-restaurantes")
                        .session(sesion))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error")
                        .value("Solo los establecimientos pueden gestionar restaurantes"));

        verify(restauranteService)
                .obtenerRestaurantesPropios(1L);
    }

    @Test
    @DisplayName("PC-32 - Rechazar consulta con usuario inexistente")
    void rechazarConsultaUsuarioInexistente() throws Exception {

        MockHttpSession sesion = crearSesion(999L);

        when(restauranteService.obtenerRestaurantesPropios(999L))
                .thenThrow(new IllegalArgumentException(
                        "El usuario no existe"
                ));

        mockMvc.perform(get("/api/restaurantes/mis-restaurantes")
                        .session(sesion))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("El usuario no existe"));

        verify(restauranteService)
                .obtenerRestaurantesPropios(999L);
    }

    @Test
    @DisplayName("PC-33 - Crear restaurante correctamente")
    void crearRestauranteCorrectamente() throws Exception {

        MockHttpSession sesion = crearSesion(5L);

        RestauranteRequest datos = new RestauranteRequest(
                "La Taberna FoodRoute",
                "Huelva",
                "Tapas",
                "Descripción de prueba",
                "Calle de prueba, 10"
        );

        RestauranteResponse restaurante = new RestauranteResponse(
                7L,
                "La Taberna FoodRoute",
                "Huelva",
                "Tapas",
                "Descripción de prueba",
                "Calle de prueba, 10"
        );

        when(restauranteService.crearRestaurante(datos, 5L))
                .thenReturn(restaurante);

        mockMvc.perform(post("/api/restaurantes")
                        .session(sesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "nombre": "La Taberna FoodRoute",
                                    "ciudad": "Huelva",
                                    "categoria": "Tapas",
                                    "descripcion": "Descripción de prueba",
                                    "direccion": "Calle de prueba, 10"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.nombre")
                        .value("La Taberna FoodRoute"))
                .andExpect(jsonPath("$.ciudad").value("Huelva"))
                .andExpect(jsonPath("$.categoria").value("Tapas"))
                .andExpect(jsonPath("$.descripcion")
                        .value("Descripción de prueba"))
                .andExpect(jsonPath("$.direccion")
                        .value("Calle de prueba, 10"))
                .andExpect(jsonPath("$.propietario").doesNotExist());

        verify(restauranteService).crearRestaurante(datos, 5L);
    }

    @Test
    @DisplayName("PC-34 - Impedir creación de restaurante sin sesión")
    void impedirCreacionRestauranteSinSesion() throws Exception {

        mockMvc.perform(post("/api/restaurantes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "nombre": "Restaurante de prueba",
                                    "ciudad": "Huelva",
                                    "categoria": "Tapas"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error")
                        .value("Debes iniciar sesión"));

        verifyNoInteractions(restauranteService);
    }

    @Test
    @DisplayName("PC-35 - Impedir creación con sesión sin usuario")
    void impedirCreacionSesionSinUsuario() throws Exception {

        MockHttpSession sesion = new MockHttpSession();

        mockMvc.perform(post("/api/restaurantes")
                        .session(sesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "nombre": "Restaurante de prueba",
                                    "ciudad": "Huelva",
                                    "categoria": "Tapas"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error")
                        .value("Debes iniciar sesión"));

        verifyNoInteractions(restauranteService);
    }

    @Test
    @DisplayName("PC-36 - Impedir creación a usuarios particulares")
    void impedirCreacionUsuarioParticular() throws Exception {

        MockHttpSession sesion = crearSesion(1L);

        RestauranteRequest datos = new RestauranteRequest(
                "Restaurante de prueba",
                "Huelva",
                "Tapas",
                null,
                null
        );

        when(restauranteService.crearRestaurante(datos, 1L))
                .thenThrow(new AccessDeniedException(
                        "Solo los establecimientos pueden gestionar restaurantes"
                ));

        mockMvc.perform(post("/api/restaurantes")
                        .session(sesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "nombre": "Restaurante de prueba",
                                    "ciudad": "Huelva",
                                    "categoria": "Tapas"
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error")
                        .value("Solo los establecimientos pueden gestionar restaurantes"));

        verify(restauranteService).crearRestaurante(datos, 1L);
    }

    @Test
    @DisplayName("PC-37 - Rechazar creación con nombre vacío")
    void rechazarCreacionDatosIncorrectos() throws Exception {

        MockHttpSession sesion = crearSesion(5L);

        RestauranteRequest datos = new RestauranteRequest(
                "",
                "Huelva",
                "Tapas",
                null,
                null
        );

        when(restauranteService.crearRestaurante(datos, 5L))
                .thenThrow(new IllegalArgumentException(
                        "El nombre debe tener entre 1 y 100 caracteres"
                ));

        mockMvc.perform(post("/api/restaurantes")
                        .session(sesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "nombre": "",
                                    "ciudad": "Huelva",
                                    "categoria": "Tapas"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("El nombre debe tener entre 1 y 100 caracteres"));

        verify(restauranteService).crearRestaurante(datos, 5L);
    }

    @Test
    @DisplayName("PC-38 - Rechazar creación con JSON incorrecto")
    void rechazarCreacionJsonIncorrecto() throws Exception {

        MockHttpSession sesion = crearSesion(5L);

        mockMvc.perform(post("/api/restaurantes")
                        .session(sesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(restauranteService);
    }

    @Test
    @DisplayName("PC-39 - Actualizar restaurante correctamente")
    void actualizarRestauranteCorrectamente() throws Exception {

        MockHttpSession sesion = crearSesion(5L);

        RestauranteRequest datos = new RestauranteRequest(
                "Restaurante actualizado",
                "Sevilla",
                "Alta cocina",
                "Nueva descripción",
                "Calle de prueba, 25"
        );

        RestauranteResponse restaurante = new RestauranteResponse(
                4L,
                "Restaurante actualizado",
                "Sevilla",
                "Alta cocina",
                "Nueva descripción",
                "Calle de prueba, 25"
        );

        when(restauranteService.actualizarRestaurante(4L, datos, 5L))
                .thenReturn(restaurante);

        mockMvc.perform(put("/api/restaurantes/4")
                        .session(sesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "nombre": "Restaurante actualizado",
                                    "ciudad": "Sevilla",
                                    "categoria": "Alta cocina",
                                    "descripcion": "Nueva descripción",
                                    "direccion": "Calle de prueba, 25"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.nombre")
                        .value("Restaurante actualizado"))
                .andExpect(jsonPath("$.ciudad").value("Sevilla"))
                .andExpect(jsonPath("$.categoria").value("Alta cocina"))
                .andExpect(jsonPath("$.descripcion")
                        .value("Nueva descripción"))
                .andExpect(jsonPath("$.direccion")
                        .value("Calle de prueba, 25"))
                .andExpect(jsonPath("$.propietario").doesNotExist());

        verify(restauranteService)
                .actualizarRestaurante(4L, datos, 5L);
    }

    @Test
    @DisplayName("PC-40 - Impedir actualización sin sesión")
    void impedirActualizacionSinSesion() throws Exception {

        mockMvc.perform(put("/api/restaurantes/4")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "nombre": "Restaurante actualizado",
                                    "ciudad": "Huelva",
                                    "categoria": "Tapas"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error")
                        .value("Debes iniciar sesión"));

        verifyNoInteractions(restauranteService);
    }

    @Test
    @DisplayName("PC-41 - Impedir actualización con sesión sin usuario")
    void impedirActualizacionSesionSinUsuario() throws Exception {

        MockHttpSession sesion = new MockHttpSession();

        mockMvc.perform(put("/api/restaurantes/4")
                        .session(sesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "nombre": "Restaurante actualizado",
                                    "ciudad": "Huelva",
                                    "categoria": "Tapas"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error")
                        .value("Debes iniciar sesión"));

        verifyNoInteractions(restauranteService);
    }

    @Test
    @DisplayName("PC-42 - Impedir actualización a usuarios particulares")
    void impedirActualizacionUsuarioParticular() throws Exception {

        MockHttpSession sesion = crearSesion(1L);

        RestauranteRequest datos = new RestauranteRequest(
                "Restaurante actualizado",
                "Huelva",
                "Tapas",
                null,
                null
        );

        when(restauranteService.actualizarRestaurante(4L, datos, 1L))
                .thenThrow(new AccessDeniedException(
                        "Solo los establecimientos pueden gestionar restaurantes"
                ));

        mockMvc.perform(put("/api/restaurantes/4")
                        .session(sesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "nombre": "Restaurante actualizado",
                                    "ciudad": "Huelva",
                                    "categoria": "Tapas"
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error")
                        .value("Solo los establecimientos pueden gestionar restaurantes"));

        verify(restauranteService)
                .actualizarRestaurante(4L, datos, 1L);
    }

    @Test
    @DisplayName("PC-43 - Impedir actualización de restaurante ajeno")
    void impedirActualizacionRestauranteAjeno() throws Exception {

        MockHttpSession sesion = crearSesion(5L);

        RestauranteRequest datos = new RestauranteRequest(
                "Restaurante actualizado",
                "Huelva",
                "Tapas",
                null,
                null
        );

        when(restauranteService.actualizarRestaurante(99L, datos, 5L))
                .thenThrow(new AccessDeniedException(
                        "No tienes permisos para gestionar este restaurante"
                ));

        mockMvc.perform(put("/api/restaurantes/99")
                        .session(sesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "nombre": "Restaurante actualizado",
                                    "ciudad": "Huelva",
                                    "categoria": "Tapas"
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error")
                        .value("No tienes permisos para gestionar este restaurante"));

        verify(restauranteService)
                .actualizarRestaurante(99L, datos, 5L);
    }

    @Test
    @DisplayName("PC-44 - Rechazar actualización con nombre vacío")
    void rechazarActualizacionDatosIncorrectos() throws Exception {

        MockHttpSession sesion = crearSesion(5L);

        RestauranteRequest datos = new RestauranteRequest(
                "",
                "Huelva",
                "Tapas",
                null,
                null
        );

        when(restauranteService.actualizarRestaurante(4L, datos, 5L))
                .thenThrow(new IllegalArgumentException(
                        "El nombre debe tener entre 1 y 100 caracteres"
                ));

        mockMvc.perform(put("/api/restaurantes/4")
                        .session(sesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "nombre": "",
                                    "ciudad": "Huelva",
                                    "categoria": "Tapas"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("El nombre debe tener entre 1 y 100 caracteres"));

        verify(restauranteService)
                .actualizarRestaurante(4L, datos, 5L);
    }

    @Test
    @DisplayName("PC-45 - Rechazar actualización con identificador negativo")
    void rechazarActualizacionIdentificadorNegativo() throws Exception {

        MockHttpSession sesion = crearSesion(5L);

        RestauranteRequest datos = new RestauranteRequest(
                "Restaurante actualizado",
                "Huelva",
                "Tapas",
                null,
                null
        );

        when(restauranteService.actualizarRestaurante(-1L, datos, 5L))
                .thenThrow(new IllegalArgumentException(
                        "El identificador del restaurante no es válido"
                ));

        mockMvc.perform(put("/api/restaurantes/-1")
                        .session(sesion)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "nombre": "Restaurante actualizado",
                                    "ciudad": "Huelva",
                                    "categoria": "Tapas"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("El identificador del restaurante no es válido"));

        verify(restauranteService)
                .actualizarRestaurante(-1L, datos, 5L);
    }

    @Test
    @DisplayName("PC-46 - Eliminar restaurante correctamente")
    void eliminarRestauranteCorrectamente() throws Exception {

        MockHttpSession sesion = crearSesion(5L);

        mockMvc.perform(delete("/api/restaurantes/4")
                        .session(sesion))
                .andExpect(status().isNoContent());

        verify(restauranteService)
                .eliminarRestaurante(4L, 5L);
    }

    @Test
    @DisplayName("PC-47 - Impedir eliminación sin sesión")
    void impedirEliminacionSinSesion() throws Exception {

        mockMvc.perform(delete("/api/restaurantes/4"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error")
                        .value("Debes iniciar sesión"));

        verifyNoInteractions(restauranteService);
    }

    @Test
    @DisplayName("PC-48 - Impedir eliminación con sesión sin usuario")
    void impedirEliminacionSesionSinUsuario() throws Exception {

        MockHttpSession sesion = new MockHttpSession();

        mockMvc.perform(delete("/api/restaurantes/4")
                        .session(sesion))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error")
                        .value("Debes iniciar sesión"));

        verifyNoInteractions(restauranteService);
    }

    @Test
    @DisplayName("PC-49 - Impedir eliminación a usuarios particulares")
    void impedirEliminacionUsuarioParticular() throws Exception {

        MockHttpSession sesion = crearSesion(1L);

        doThrow(new AccessDeniedException(
                "Solo los establecimientos pueden gestionar restaurantes"
        )).when(restauranteService)
                .eliminarRestaurante(4L, 1L);

        mockMvc.perform(delete("/api/restaurantes/4")
                        .session(sesion))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error")
                        .value("Solo los establecimientos pueden gestionar restaurantes"));

        verify(restauranteService)
                .eliminarRestaurante(4L, 1L);
    }

    @Test
    @DisplayName("PC-50 - Impedir eliminación de restaurante ajeno")
    void impedirEliminacionRestauranteAjeno() throws Exception {

        MockHttpSession sesion = crearSesion(5L);

        doThrow(new AccessDeniedException(
                "No tienes permisos para gestionar este restaurante"
        )).when(restauranteService)
                .eliminarRestaurante(99L, 5L);

        mockMvc.perform(delete("/api/restaurantes/99")
                        .session(sesion))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error")
                        .value("No tienes permisos para gestionar este restaurante"));

        verify(restauranteService)
                .eliminarRestaurante(99L, 5L);
    }

    @Test
    @DisplayName("PC-51 - Impedir eliminación de restaurante con reseñas")
    void impedirEliminacionRestauranteConResenas() throws Exception {

        MockHttpSession sesion = crearSesion(5L);

        doThrow(new IllegalStateException(
                "No se puede eliminar un restaurante con reseñas asociadas"
        )).when(restauranteService)
                .eliminarRestaurante(4L, 5L);

        mockMvc.perform(delete("/api/restaurantes/4")
                        .session(sesion))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error")
                        .value("No se puede eliminar un restaurante con reseñas asociadas"));

        verify(restauranteService)
                .eliminarRestaurante(4L, 5L);
    }

    @Test
    @DisplayName("PC-52 - Rechazar eliminación con identificador negativo")
    void rechazarEliminacionIdentificadorNegativo() throws Exception {

        MockHttpSession sesion = crearSesion(5L);

        doThrow(new IllegalArgumentException(
                "El identificador del restaurante no es válido"
        )).when(restauranteService)
                .eliminarRestaurante(-1L, 5L);

        mockMvc.perform(delete("/api/restaurantes/-1")
                        .session(sesion))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("El identificador del restaurante no es válido"));

        verify(restauranteService)
                .eliminarRestaurante(-1L, 5L);
    }

    @Test
    @DisplayName("PC-53 - Gestionar error de integridad al eliminar")
    void gestionarErrorIntegridadAlEliminar() throws Exception {

        MockHttpSession sesion = crearSesion(5L);

        doThrow(new IllegalStateException(
                "No se puede eliminar el restaurante porque tiene datos asociados"
        )).when(restauranteService)
                .eliminarRestaurante(4L, 5L);

        mockMvc.perform(delete("/api/restaurantes/4")
                        .session(sesion))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error")
                        .value("No se puede eliminar el restaurante porque tiene datos asociados"));

        verify(restauranteService)
                .eliminarRestaurante(4L, 5L);
    }
}