package com.foodroute.service;

import com.foodroute.dto.RestauranteRequest;
import com.foodroute.dto.RestauranteResponse;
import com.foodroute.model.Restaurante;
import com.foodroute.model.RolUsuario;
import com.foodroute.model.Usuario;
import com.foodroute.repository.ResenaRepository;
import com.foodroute.repository.RestauranteRepository;
import com.foodroute.repository.UsuarioRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RestauranteServiceTest {

    @Mock
    private RestauranteRepository restauranteRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private ResenaRepository resenaRepository;

    @InjectMocks
    private RestauranteService restauranteService;

    private Usuario establecimiento;
    private Usuario usuarioParticular;
    private Restaurante restaurante;
    private RestauranteRequest datosValidos;

    @BeforeEach
    void prepararDatos() {

        establecimiento = new Usuario();
        establecimiento.setNombre("Establecimiento de prueba");
        establecimiento.setEmail("establecimiento@prueba.com");
        establecimiento.setRol(RolUsuario.ESTABLECIMIENTO);

        usuarioParticular = new Usuario();
        usuarioParticular.setNombre("Usuario de prueba");
        usuarioParticular.setEmail("usuario@prueba.com");
        usuarioParticular.setRol(RolUsuario.USUARIO);

        restaurante = new Restaurante();
        restaurante.setNombre("Restaurante de prueba");
        restaurante.setCiudad("Huelva");
        restaurante.setCategoria("Tapas");
        restaurante.setDescripcion("Descripción de prueba");
        restaurante.setDireccion("Calle de prueba, 10");
        restaurante.setPropietario(establecimiento);

        datosValidos = new RestauranteRequest(
                "Restaurante de prueba",
                "Huelva",
                "Tapas",
                "Descripción de prueba",
                "Calle de prueba, 10"
        );
    }

    @Test
    @DisplayName("PRS-01 - Crear restaurante correctamente")
    void crearRestauranteCorrectamente() {

        when(usuarioRepository.findById(5L))
                .thenReturn(Optional.of(establecimiento));

        when(restauranteRepository.save(any(Restaurante.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        RestauranteResponse resultado =
                restauranteService.crearRestaurante(datosValidos, 5L);

        assertNotNull(resultado);
        assertEquals("Restaurante de prueba", resultado.nombre());
        assertEquals("Huelva", resultado.ciudad());
        assertEquals("Tapas", resultado.categoria());
        assertEquals("Descripción de prueba", resultado.descripcion());
        assertEquals("Calle de prueba, 10", resultado.direccion());

        verify(restauranteRepository).save(any(Restaurante.class));
    }

    @Test
    @DisplayName("PRS-02 - Asignar correctamente el propietario")
    void asignarPropietarioCorrectamente() {

        when(usuarioRepository.findById(5L))
                .thenReturn(Optional.of(establecimiento));

        when(restauranteRepository.save(any(Restaurante.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        restauranteService.crearRestaurante(datosValidos, 5L);

        verify(restauranteRepository).save(argThat(guardado ->
                guardado.getPropietario() == establecimiento
        ));
    }

    @Test
    @DisplayName("PRS-03 - Impedir la creación a usuarios particulares")
    void impedirCreacionUsuarioParticular() {

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuarioParticular));

        AccessDeniedException excepcion = assertThrows(
                AccessDeniedException.class,
                () -> restauranteService.crearRestaurante(datosValidos, 1L)
        );

        assertEquals(
                "Solo los establecimientos pueden gestionar restaurantes",
                excepcion.getMessage()
        );

        verifyNoInteractions(restauranteRepository);
    }

    @Test
    @DisplayName("PRS-04 - Impedir la creación con usuario inexistente")
    void impedirCreacionUsuarioInexistente() {

        when(usuarioRepository.findById(999L))
                .thenReturn(Optional.empty());

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> restauranteService.crearRestaurante(datosValidos, 999L)
        );

        assertEquals(
                "El usuario no existe",
                excepcion.getMessage()
        );

        verifyNoInteractions(restauranteRepository);
    }

    @Test
    @DisplayName("PRS-05 - Rechazar identificador de usuario nulo")
    void rechazarIdentificadorUsuarioNulo() {

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> restauranteService.crearRestaurante(datosValidos, null)
        );

        assertEquals(
                "El identificador del usuario es obligatorio",
                excepcion.getMessage()
        );

        verifyNoInteractions(usuarioRepository);
        verifyNoInteractions(restauranteRepository);
    }

    @Test
    @DisplayName("PRS-06 - Rechazar datos de restaurante nulos")
    void rechazarDatosNulos() {

        when(usuarioRepository.findById(5L))
                .thenReturn(Optional.of(establecimiento));

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> restauranteService.crearRestaurante(null, 5L)
        );

        assertEquals(
                "El nombre, la ciudad y la categoría son obligatorios",
                excepcion.getMessage()
        );

        verifyNoInteractions(restauranteRepository);
    }

    @Test
    @DisplayName("PRS-07 - Rechazar nombre vacío")
    void rechazarNombreVacio() {

        when(usuarioRepository.findById(5L))
                .thenReturn(Optional.of(establecimiento));

        RestauranteRequest datos = new RestauranteRequest(
                "",
                "Huelva",
                "Tapas",
                null,
                null
        );

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> restauranteService.crearRestaurante(datos, 5L)
        );

        assertEquals(
                "El nombre debe tener entre 1 y 100 caracteres",
                excepcion.getMessage()
        );

        verifyNoInteractions(restauranteRepository);
    }

    @Test
    @DisplayName("PRS-08 - Rechazar nombre superior a 100 caracteres")
    void rechazarNombreDemasiadoLargo() {

        when(usuarioRepository.findById(5L))
                .thenReturn(Optional.of(establecimiento));

        RestauranteRequest datos = new RestauranteRequest(
                "A".repeat(101),
                "Huelva",
                "Tapas",
                null,
                null
        );

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> restauranteService.crearRestaurante(datos, 5L)
        );

        assertEquals(
                "El nombre debe tener entre 1 y 100 caracteres",
                excepcion.getMessage()
        );

        verifyNoInteractions(restauranteRepository);
    }

    @Test
    @DisplayName("PRS-09 - Rechazar ciudad vacía")
    void rechazarCiudadVacia() {

        when(usuarioRepository.findById(5L))
                .thenReturn(Optional.of(establecimiento));

        RestauranteRequest datos = new RestauranteRequest(
                "Restaurante de prueba",
                "",
                "Tapas",
                null,
                null
        );

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> restauranteService.crearRestaurante(datos, 5L)
        );

        assertEquals(
                "La ciudad debe tener entre 1 y 100 caracteres",
                excepcion.getMessage()
        );

        verifyNoInteractions(restauranteRepository);
    }

    @Test
    @DisplayName("PRS-10 - Rechazar ciudad superior a 100 caracteres")
    void rechazarCiudadDemasiadoLarga() {

        when(usuarioRepository.findById(5L))
                .thenReturn(Optional.of(establecimiento));

        RestauranteRequest datos = new RestauranteRequest(
                "Restaurante de prueba",
                "A".repeat(101),
                "Tapas",
                null,
                null
        );

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> restauranteService.crearRestaurante(datos, 5L)
        );

        assertEquals(
                "La ciudad debe tener entre 1 y 100 caracteres",
                excepcion.getMessage()
        );

        verifyNoInteractions(restauranteRepository);
    }

    @Test
    @DisplayName("PRS-11 - Rechazar categoría vacía")
    void rechazarCategoriaVacia() {

        when(usuarioRepository.findById(5L))
                .thenReturn(Optional.of(establecimiento));

        RestauranteRequest datos = new RestauranteRequest(
                "Restaurante de prueba",
                "Huelva",
                "",
                null,
                null
        );

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> restauranteService.crearRestaurante(datos, 5L)
        );

        assertEquals(
                "La categoría debe tener entre 1 y 100 caracteres",
                excepcion.getMessage()
        );

        verifyNoInteractions(restauranteRepository);
    }

    @Test
    @DisplayName("PRS-12 - Rechazar categoría superior a 100 caracteres")
    void rechazarCategoriaDemasiadoLarga() {

        when(usuarioRepository.findById(5L))
                .thenReturn(Optional.of(establecimiento));

        RestauranteRequest datos = new RestauranteRequest(
                "Restaurante de prueba",
                "Huelva",
                "A".repeat(101),
                null,
                null
        );

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> restauranteService.crearRestaurante(datos, 5L)
        );

        assertEquals(
                "La categoría debe tener entre 1 y 100 caracteres",
                excepcion.getMessage()
        );

        verifyNoInteractions(restauranteRepository);
    }

    @Test
    @DisplayName("PRS-13 - Rechazar descripción superior a 2000 caracteres")
    void rechazarDescripcionDemasiadoLarga() {

        when(usuarioRepository.findById(5L))
                .thenReturn(Optional.of(establecimiento));

        RestauranteRequest datos = new RestauranteRequest(
                "Restaurante de prueba",
                "Huelva",
                "Tapas",
                "A".repeat(2001),
                null
        );

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> restauranteService.crearRestaurante(datos, 5L)
        );

        assertEquals(
                "La descripción no puede superar 2000 caracteres",
                excepcion.getMessage()
        );

        verifyNoInteractions(restauranteRepository);
    }

    @Test
    @DisplayName("PRS-14 - Rechazar dirección superior a 200 caracteres")
    void rechazarDireccionDemasiadoLarga() {

        when(usuarioRepository.findById(5L))
                .thenReturn(Optional.of(establecimiento));

        RestauranteRequest datos = new RestauranteRequest(
                "Restaurante de prueba",
                "Huelva",
                "Tapas",
                null,
                "A".repeat(201)
        );

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> restauranteService.crearRestaurante(datos, 5L)
        );

        assertEquals(
                "La dirección no puede superar 200 caracteres",
                excepcion.getMessage()
        );

        verifyNoInteractions(restauranteRepository);
    }

    @Test
    @DisplayName("PRS-15 - Normalizar espacios de los datos del restaurante")
    void normalizarEspaciosRestaurante() {

        when(usuarioRepository.findById(5L))
                .thenReturn(Optional.of(establecimiento));

        when(restauranteRepository.save(any(Restaurante.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        RestauranteRequest datos = new RestauranteRequest(
                "  Restaurante de prueba  ",
                "  Huelva  ",
                "  Tapas  ",
                "  Descripción de prueba  ",
                "  Calle de prueba, 10  "
        );

        RestauranteResponse resultado =
                restauranteService.crearRestaurante(datos, 5L);

        assertEquals("Restaurante de prueba", resultado.nombre());
        assertEquals("Huelva", resultado.ciudad());
        assertEquals("Tapas", resultado.categoria());
        assertEquals("Descripción de prueba", resultado.descripcion());
        assertEquals("Calle de prueba, 10", resultado.direccion());

        verify(restauranteRepository).save(any(Restaurante.class));
    }

    @Test
    @DisplayName("PRS-16 - Convertir campos opcionales vacíos en null")
    void convertirCamposOpcionalesVaciosEnNull() {

        when(usuarioRepository.findById(5L))
                .thenReturn(Optional.of(establecimiento));

        when(restauranteRepository.save(any(Restaurante.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        RestauranteRequest datos = new RestauranteRequest(
                "Restaurante de prueba",
                "Huelva",
                "Tapas",
                "   ",
                "   "
        );

        RestauranteResponse resultado =
                restauranteService.crearRestaurante(datos, 5L);

        assertNotNull(resultado);
        assertNull(resultado.descripcion());
        assertNull(resultado.direccion());

        verify(restauranteRepository).save(argThat(guardado ->
                guardado.getDescripcion() == null &&
                        guardado.getDireccion() == null
        ));
    }

    @Test
    @DisplayName("PRS-17 - Consultar restaurantes propios correctamente")
    void consultarRestaurantesPropiosCorrectamente() {

        when(usuarioRepository.findById(5L))
                .thenReturn(Optional.of(establecimiento));

        when(restauranteRepository.findByPropietarioIdOrderByNombreAsc(5L))
                .thenReturn(List.of(restaurante));

        List<RestauranteResponse> resultado =
                restauranteService.obtenerRestaurantesPropios(5L);

        assertNotNull(resultado);
        assertEquals(1, resultado.size());

        assertEquals("Restaurante de prueba", resultado.get(0).nombre());
        assertEquals("Huelva", resultado.get(0).ciudad());
        assertEquals("Tapas", resultado.get(0).categoria());

        verify(restauranteRepository)
                .findByPropietarioIdOrderByNombreAsc(5L);
    }

    @Test
    @DisplayName("PRS-18 - Consultar establecimiento sin restaurantes")
    void consultarEstablecimientoSinRestaurantes() {

        when(usuarioRepository.findById(5L))
                .thenReturn(Optional.of(establecimiento));

        when(restauranteRepository.findByPropietarioIdOrderByNombreAsc(5L))
                .thenReturn(List.of());

        List<RestauranteResponse> resultado =
                restauranteService.obtenerRestaurantesPropios(5L);

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verify(restauranteRepository)
                .findByPropietarioIdOrderByNombreAsc(5L);
    }

    @Test
    @DisplayName("PRS-19 - Impedir consulta privada a usuarios particulares")
    void impedirConsultaUsuarioParticular() {

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuarioParticular));

        AccessDeniedException excepcion = assertThrows(
                AccessDeniedException.class,
                () -> restauranteService.obtenerRestaurantesPropios(1L)
        );

        assertEquals(
                "Solo los establecimientos pueden gestionar restaurantes",
                excepcion.getMessage()
        );

        verifyNoInteractions(restauranteRepository);
    }

    @Test
    @DisplayName("PRS-20 - Impedir consulta con usuario inexistente")
    void impedirConsultaUsuarioInexistente() {

        when(usuarioRepository.findById(999L))
                .thenReturn(Optional.empty());

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> restauranteService.obtenerRestaurantesPropios(999L)
        );

        assertEquals(
                "El usuario no existe",
                excepcion.getMessage()
        );

        verifyNoInteractions(restauranteRepository);
    }

    @Test
    @DisplayName("PRS-21 - Rechazar consulta con identificador nulo")
    void rechazarConsultaIdentificadorNulo() {

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> restauranteService.obtenerRestaurantesPropios(null)
        );

        assertEquals(
                "El identificador del usuario es obligatorio",
                excepcion.getMessage()
        );

        verifyNoInteractions(usuarioRepository);
        verifyNoInteractions(restauranteRepository);
    }

    @Test
    @DisplayName("PRS-22 - Conservar orden alfabético de restaurantes")
    void conservarOrdenAlfabeticoRestaurantes() {

        Restaurante primero = new Restaurante();
        primero.setNombre("Alameda");
        primero.setCiudad("Huelva");
        primero.setCategoria("Tapas");
        primero.setPropietario(establecimiento);

        Restaurante segundo = new Restaurante();
        segundo.setNombre("Zona Gourmet");
        segundo.setCiudad("Sevilla");
        segundo.setCategoria("Alta cocina");
        segundo.setPropietario(establecimiento);

        when(usuarioRepository.findById(5L))
                .thenReturn(Optional.of(establecimiento));

        when(restauranteRepository.findByPropietarioIdOrderByNombreAsc(5L))
                .thenReturn(List.of(primero, segundo));

        List<RestauranteResponse> resultado =
                restauranteService.obtenerRestaurantesPropios(5L);

        assertEquals(2, resultado.size());

        assertEquals("Alameda", resultado.get(0).nombre());
        assertEquals("Zona Gourmet", resultado.get(1).nombre());

        verify(restauranteRepository)
                .findByPropietarioIdOrderByNombreAsc(5L);
    }

    @Test
    @DisplayName("PRS-23 - Actualizar restaurante correctamente")
    void actualizarRestauranteCorrectamente() {

        when(usuarioRepository.findById(5L))
                .thenReturn(Optional.of(establecimiento));

        when(restauranteRepository.findByIdAndPropietarioId(4L, 5L))
                .thenReturn(Optional.of(restaurante));

        when(restauranteRepository.save(any(Restaurante.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        RestauranteRequest datos = new RestauranteRequest(
                "Restaurante actualizado",
                "Sevilla",
                "Alta cocina",
                "Nueva descripción",
                "Calle de prueba, 25"
        );

        RestauranteResponse resultado =
                restauranteService.actualizarRestaurante(4L, datos, 5L);

        assertNotNull(resultado);
        assertEquals("Restaurante actualizado", resultado.nombre());
        assertEquals("Sevilla", resultado.ciudad());
        assertEquals("Alta cocina", resultado.categoria());
        assertEquals("Nueva descripción", resultado.descripcion());
        assertEquals("Calle de prueba, 25", resultado.direccion());

        verify(restauranteRepository).save(restaurante);
    }

    @Test
    @DisplayName("PRS-24 - Conservar propietario al actualizar restaurante")
    void conservarPropietarioAlActualizar() {

        when(usuarioRepository.findById(5L))
                .thenReturn(Optional.of(establecimiento));

        when(restauranteRepository.findByIdAndPropietarioId(4L, 5L))
                .thenReturn(Optional.of(restaurante));

        when(restauranteRepository.save(any(Restaurante.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        restauranteService.actualizarRestaurante(4L, datosValidos, 5L);

        assertSame(establecimiento, restaurante.getPropietario());

        verify(restauranteRepository).save(argThat(guardado ->
                guardado.getPropietario() == establecimiento
        ));
    }

    @Test
    @DisplayName("PRS-25 - Impedir actualización de restaurante ajeno")
    void impedirActualizacionRestauranteAjeno() {

        when(usuarioRepository.findById(5L))
                .thenReturn(Optional.of(establecimiento));

        when(restauranteRepository.findByIdAndPropietarioId(99L, 5L))
                .thenReturn(Optional.empty());

        AccessDeniedException excepcion = assertThrows(
                AccessDeniedException.class,
                () -> restauranteService.actualizarRestaurante(
                        99L, datosValidos, 5L
                )
        );

        assertEquals(
                "No tienes permisos para gestionar este restaurante",
                excepcion.getMessage()
        );

        verify(restauranteRepository, never())
                .save(any(Restaurante.class));
    }

    @Test
    @DisplayName("PRS-26 - Impedir actualización a usuarios particulares")
    void impedirActualizacionUsuarioParticular() {

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuarioParticular));

        AccessDeniedException excepcion = assertThrows(
                AccessDeniedException.class,
                () -> restauranteService.actualizarRestaurante(
                        4L, datosValidos, 1L
                )
        );

        assertEquals(
                "Solo los establecimientos pueden gestionar restaurantes",
                excepcion.getMessage()
        );

        verifyNoInteractions(restauranteRepository);
    }

    @Test
    @DisplayName("PRS-27 - Rechazar actualización con identificador nulo")
    void rechazarActualizacionIdentificadorNulo() {

        when(usuarioRepository.findById(5L))
                .thenReturn(Optional.of(establecimiento));

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> restauranteService.actualizarRestaurante(
                        null, datosValidos, 5L
                )
        );

        assertEquals(
                "El identificador del restaurante no es válido",
                excepcion.getMessage()
        );

        verifyNoInteractions(restauranteRepository);
    }

    @Test
    @DisplayName("PRS-28 - Rechazar actualización con identificador negativo")
    void rechazarActualizacionIdentificadorNegativo() {

        when(usuarioRepository.findById(5L))
                .thenReturn(Optional.of(establecimiento));

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> restauranteService.actualizarRestaurante(
                        -1L, datosValidos, 5L
                )
        );

        assertEquals(
                "El identificador del restaurante no es válido",
                excepcion.getMessage()
        );

        verifyNoInteractions(restauranteRepository);
    }

    @Test
    @DisplayName("PRS-29 - Rechazar actualización con nombre vacío")
    void rechazarActualizacionDatosIncorrectos() {

        when(usuarioRepository.findById(5L))
                .thenReturn(Optional.of(establecimiento));

        when(restauranteRepository.findByIdAndPropietarioId(4L, 5L))
                .thenReturn(Optional.of(restaurante));

        RestauranteRequest datos = new RestauranteRequest(
                "",
                "Huelva",
                "Tapas",
                null,
                null
        );

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> restauranteService.actualizarRestaurante(
                        4L, datos, 5L
                )
        );

        assertEquals(
                "El nombre debe tener entre 1 y 100 caracteres",
                excepcion.getMessage()
        );

        assertEquals("Restaurante de prueba", restaurante.getNombre());

        verify(restauranteRepository, never())
                .save(any(Restaurante.class));
    }

    @Test
    @DisplayName("PRS-30 - Eliminar restaurante correctamente")
    void eliminarRestauranteCorrectamente() {

        when(usuarioRepository.findById(5L))
                .thenReturn(Optional.of(establecimiento));

        when(restauranteRepository.findByIdAndPropietarioId(4L, 5L))
                .thenReturn(Optional.of(restaurante));

        when(resenaRepository.existsByRestauranteId(4L))
                .thenReturn(false);

        assertDoesNotThrow(() ->
                restauranteService.eliminarRestaurante(4L, 5L)
        );

        verify(resenaRepository).existsByRestauranteId(4L);
        verify(restauranteRepository).delete(restaurante);
        verify(restauranteRepository).flush();
    }

    @Test
    @DisplayName("PRS-31 - Impedir eliminación de restaurante con reseñas")
    void impedirEliminacionRestauranteConResenas() {

        when(usuarioRepository.findById(5L))
                .thenReturn(Optional.of(establecimiento));

        when(restauranteRepository.findByIdAndPropietarioId(4L, 5L))
                .thenReturn(Optional.of(restaurante));

        when(resenaRepository.existsByRestauranteId(4L))
                .thenReturn(true);

        IllegalStateException excepcion = assertThrows(
                IllegalStateException.class,
                () -> restauranteService.eliminarRestaurante(4L, 5L)
        );

        assertEquals(
                "No se puede eliminar un restaurante con reseñas asociadas",
                excepcion.getMessage()
        );

        verify(restauranteRepository, never())
                .delete(any(Restaurante.class));

        verify(restauranteRepository, never()).flush();
    }

    @Test
    @DisplayName("PRS-32 - Impedir eliminación de restaurante ajeno")
    void impedirEliminacionRestauranteAjeno() {

        when(usuarioRepository.findById(5L))
                .thenReturn(Optional.of(establecimiento));

        when(restauranteRepository.findByIdAndPropietarioId(99L, 5L))
                .thenReturn(Optional.empty());

        AccessDeniedException excepcion = assertThrows(
                AccessDeniedException.class,
                () -> restauranteService.eliminarRestaurante(99L, 5L)
        );

        assertEquals(
                "No tienes permisos para gestionar este restaurante",
                excepcion.getMessage()
        );

        verify(restauranteRepository, never())
                .delete(any(Restaurante.class));

        verifyNoInteractions(resenaRepository);
    }

    @Test
    @DisplayName("PRS-33 - Impedir eliminación a usuarios particulares")
    void impedirEliminacionUsuarioParticular() {

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuarioParticular));

        AccessDeniedException excepcion = assertThrows(
                AccessDeniedException.class,
                () -> restauranteService.eliminarRestaurante(4L, 1L)
        );

        assertEquals(
                "Solo los establecimientos pueden gestionar restaurantes",
                excepcion.getMessage()
        );

        verifyNoInteractions(restauranteRepository);
        verifyNoInteractions(resenaRepository);
    }

    @Test
    @DisplayName("PRS-34 - Rechazar eliminación con identificador nulo")
    void rechazarEliminacionIdentificadorNulo() {

        when(usuarioRepository.findById(5L))
                .thenReturn(Optional.of(establecimiento));

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> restauranteService.eliminarRestaurante(null, 5L)
        );

        assertEquals(
                "El identificador del restaurante no es válido",
                excepcion.getMessage()
        );

        verifyNoInteractions(restauranteRepository);
        verifyNoInteractions(resenaRepository);
    }

    @Test
    @DisplayName("PRS-35 - Rechazar eliminación con identificador negativo")
    void rechazarEliminacionIdentificadorNegativo() {

        when(usuarioRepository.findById(5L))
                .thenReturn(Optional.of(establecimiento));

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> restauranteService.eliminarRestaurante(-1L, 5L)
        );

        assertEquals(
                "El identificador del restaurante no es válido",
                excepcion.getMessage()
        );

        verifyNoInteractions(restauranteRepository);
        verifyNoInteractions(resenaRepository);
    }

    @Test
    @DisplayName("PRS-36 - Impedir eliminación con usuario inexistente")
    void impedirEliminacionUsuarioInexistente() {

        when(usuarioRepository.findById(999L))
                .thenReturn(Optional.empty());

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> restauranteService.eliminarRestaurante(4L, 999L)
        );

        assertEquals(
                "El usuario no existe",
                excepcion.getMessage()
        );

        verifyNoInteractions(restauranteRepository);
        verifyNoInteractions(resenaRepository);
    }

    @Test
    @DisplayName("PRS-37 - Gestionar error de integridad al eliminar")
    void gestionarErrorIntegridadAlEliminar() {

        when(usuarioRepository.findById(5L))
                .thenReturn(Optional.of(establecimiento));

        when(restauranteRepository.findByIdAndPropietarioId(4L, 5L))
                .thenReturn(Optional.of(restaurante));

        when(resenaRepository.existsByRestauranteId(4L))
                .thenReturn(false);

        doThrow(new DataIntegrityViolationException(
                "Error de integridad referencial"
        )).when(restauranteRepository).flush();

        IllegalStateException excepcion = assertThrows(
                IllegalStateException.class,
                () -> restauranteService.eliminarRestaurante(4L, 5L)
        );

        assertEquals(
                "No se puede eliminar el restaurante porque tiene datos asociados",
                excepcion.getMessage()
        );

        assertInstanceOf(
                DataIntegrityViolationException.class,
                excepcion.getCause()
        );

        verify(restauranteRepository).delete(restaurante);
        verify(restauranteRepository).flush();
    }
}