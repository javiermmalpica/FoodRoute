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

@ExtendWith(MockitoExtension.class)
class RestauranteControllerTest {

    @Mock
    private RestauranteRepository restauranteRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void configurar() {

        RestauranteController controlador =
                new RestauranteController(restauranteRepository);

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
}