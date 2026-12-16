package com.foodroute.service;

import com.foodroute.dto.CrearResenaRequest;
import com.foodroute.dto.ResenaResponse;
import com.foodroute.model.Resena;
import com.foodroute.model.Restaurante;
import com.foodroute.model.Usuario;
import com.foodroute.repository.ResenaRepository;
import com.foodroute.repository.RestauranteRepository;
import com.foodroute.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResenaServiceTest {

    @Mock
    private ResenaRepository resenaRepository;

    @Mock
    private RestauranteRepository restauranteRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    private ResenaService resenaService;

    @BeforeEach
    void configurar() {
        resenaService = new ResenaService(
                resenaRepository,
                restauranteRepository,
                usuarioRepository
        );
    }

    // Método auxiliar para preparar una solicitud válida
    private CrearResenaRequest crearDatosValidos() {
        CrearResenaRequest datos = new CrearResenaRequest();
        datos.setRestauranteId(1L);
        datos.setPuntuacion(5);
        datos.setComentario("Excelente restaurante");
        return datos;
    }

    // Método auxiliar para simular un guardado correcto
    private void prepararGuardadoCorrecto() {

        Usuario usuario = new Usuario();
        Restaurante restaurante = new Restaurante();

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(restauranteRepository.findById(1L))
                .thenReturn(Optional.of(restaurante));

        Resena resenaGuardada = mock(Resena.class);

        when(resenaGuardada.getId()).thenReturn(1L);

        when(resenaRepository.save(any(Resena.class)))
                .thenReturn(resenaGuardada);
    }

    // PU-14: Crear reseña con datos correctos
    @Test
    void crearResenaConDatosCorrectos() {

        CrearResenaRequest datos = crearDatosValidos();

        prepararGuardadoCorrecto();

        Long resultado = resenaService.crearResena(datos, 1L);

        assertEquals(1L, resultado);

        verify(usuarioRepository).findById(1L);
        verify(restauranteRepository).findById(1L);

        ArgumentCaptor<Resena> captor =
                ArgumentCaptor.forClass(Resena.class);

        verify(resenaRepository).save(captor.capture());

        Resena resena = captor.getValue();

        assertEquals(5, resena.getPuntuacion());
        assertEquals("Excelente restaurante",
                resena.getComentario());

        assertNotNull(resena.getUsuario());
        assertNotNull(resena.getRestaurante());
    }

    // PU-15: Crear reseña con datos nulos
    @Test
    void crearResenaConDatosNulos() {

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> resenaService.crearResena(null, 1L)
        );

        assertEquals("Faltan datos obligatorios",
                excepcion.getMessage());

        verifyNoInteractions(
                resenaRepository,
                restauranteRepository,
                usuarioRepository
        );
    }

    // PU-16: Crear reseña sin identificador de usuario
    @Test
    void crearResenaSinUsuarioId() {

        CrearResenaRequest datos = crearDatosValidos();

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> resenaService.crearResena(datos, null)
        );

        assertEquals("Faltan datos obligatorios",
                excepcion.getMessage());

        verifyNoInteractions(
                resenaRepository,
                restauranteRepository,
                usuarioRepository
        );
    }

    // PU-17: Crear reseña sin identificador de restaurante
    @Test
    void crearResenaSinRestauranteId() {

        CrearResenaRequest datos = crearDatosValidos();
        datos.setRestauranteId(null);

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> resenaService.crearResena(datos, 1L)
        );

        assertEquals("Faltan datos obligatorios",
                excepcion.getMessage());

        verifyNoInteractions(
                resenaRepository,
                restauranteRepository,
                usuarioRepository
        );
    }

    // PU-18: Crear reseña sin puntuación
    @Test
    void crearResenaSinPuntuacion() {

        CrearResenaRequest datos = crearDatosValidos();
        datos.setPuntuacion(null);

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> resenaService.crearResena(datos, 1L)
        );

        assertEquals("Faltan datos obligatorios",
                excepcion.getMessage());

        verifyNoInteractions(
                resenaRepository,
                restauranteRepository,
                usuarioRepository
        );
    }

    // PU-19: Puntuación inferior a 1
    @Test
    void crearResenaConPuntuacionInferiorAlMinimo() {

        CrearResenaRequest datos = crearDatosValidos();
        datos.setPuntuacion(0);

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> resenaService.crearResena(datos, 1L)
        );

        assertEquals("La puntuación debe estar entre 1 y 5",
                excepcion.getMessage());

        verifyNoInteractions(
                resenaRepository,
                restauranteRepository,
                usuarioRepository
        );
    }

    // PU-20: Puntuación superior a 5
    @Test
    void crearResenaConPuntuacionSuperiorAlMaximo() {

        CrearResenaRequest datos = crearDatosValidos();
        datos.setPuntuacion(6);

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> resenaService.crearResena(datos, 1L)
        );

        assertEquals("La puntuación debe estar entre 1 y 5",
                excepcion.getMessage());

        verifyNoInteractions(
                resenaRepository,
                restauranteRepository,
                usuarioRepository
        );
    }

    // PU-21: Comentario superior a 1000 caracteres
    @Test
    void crearResenaConComentarioDemasiadoLargo() {

        CrearResenaRequest datos = crearDatosValidos();
        datos.setComentario("a".repeat(1001));

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> resenaService.crearResena(datos, 1L)
        );

        assertEquals("El comentario no puede superar 1000 caracteres",
                excepcion.getMessage());

        verifyNoInteractions(
                resenaRepository,
                restauranteRepository,
                usuarioRepository
        );
    }

    // PU-22: Usuario inexistente
    @Test
    void crearResenaConUsuarioInexistente() {

        CrearResenaRequest datos = crearDatosValidos();

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.empty());

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> resenaService.crearResena(datos, 1L)
        );

        assertEquals("El usuario no existe",
                excepcion.getMessage());

        verify(usuarioRepository).findById(1L);

        verifyNoInteractions(
                restauranteRepository,
                resenaRepository
        );
    }

    // PU-23: Restaurante inexistente
    @Test
    void crearResenaConRestauranteInexistente() {

        CrearResenaRequest datos = crearDatosValidos();

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(new Usuario()));

        when(restauranteRepository.findById(1L))
                .thenReturn(Optional.empty());

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> resenaService.crearResena(datos, 1L)
        );

        assertEquals("El restaurante no existe",
                excepcion.getMessage());

        verify(usuarioRepository).findById(1L);
        verify(restauranteRepository).findById(1L);

        verifyNoInteractions(resenaRepository);
    }

    // PU-24: Crear reseña sin comentario
    @Test
    void crearResenaSinComentario() {

        CrearResenaRequest datos = crearDatosValidos();
        datos.setComentario(null);

        prepararGuardadoCorrecto();

        Long resultado = resenaService.crearResena(datos, 1L);

        assertEquals(1L, resultado);

        ArgumentCaptor<Resena> captor =
                ArgumentCaptor.forClass(Resena.class);

        verify(resenaRepository).save(captor.capture());

        assertNull(captor.getValue().getComentario());
    }

    // PU-25: Eliminar espacios sobrantes del comentario
    @Test
    void crearResenaEliminandoEspaciosDelComentario() {

        CrearResenaRequest datos = crearDatosValidos();
        datos.setComentario("   Excelente restaurante   ");

        prepararGuardadoCorrecto();

        resenaService.crearResena(datos, 1L);

        ArgumentCaptor<Resena> captor =
                ArgumentCaptor.forClass(Resena.class);

        verify(resenaRepository).save(captor.capture());

        assertEquals("Excelente restaurante",
                captor.getValue().getComentario());
    }

    // PU-26: Consultar reseñas de un restaurante
    @Test
    void obtenerResenasDeRestauranteExistente() {

        // 1. Preparar los datos
        Usuario usuario = new Usuario();
        usuario.setNombre("Usuario Test");

        Restaurante restaurante = mock(Restaurante.class);

        when(restaurante.getId()).thenReturn(1L);

        LocalDateTime fecha = LocalDateTime.of(
                2026, 12, 16, 17, 0);

        Resena resena = mock(Resena.class);

        when(resena.getId()).thenReturn(10L);
        when(resena.getUsuario()).thenReturn(usuario);
        when(resena.getRestaurante()).thenReturn(restaurante);
        when(resena.getPuntuacion()).thenReturn(5);
        when(resena.getComentario())
                .thenReturn("Excelente restaurante");
        when(resena.getFechaPublicacion()).thenReturn(fecha);

        // 2. Configurar los repositorios simulados
        when(restauranteRepository.existsById(1L))
                .thenReturn(true);

        when(resenaRepository.findByRestauranteId(1L))
                .thenReturn(List.of(resena));

        // 3. Ejecutar el método
        List<ResenaResponse> resultado =
                resenaService.obtenerResenasRestaurante(1L);

        // 4. Comprobar la lista
        assertNotNull(resultado);
        assertEquals(1, resultado.size());

        // 5. Comprobar todos los campos de la respuesta
        ResenaResponse respuesta = resultado.get(0);

        assertEquals(10L, respuesta.id());
        assertEquals("Usuario Test", respuesta.usuario());
        assertEquals(1L, respuesta.restauranteId());
        assertEquals(5, respuesta.puntuacion());
        assertEquals("Excelente restaurante",
                respuesta.comentario());
        assertEquals(fecha, respuesta.fechaPublicacion());

        // 6. Verificar las llamadas a los repositorios
        verify(restauranteRepository).existsById(1L);
        verify(resenaRepository).findByRestauranteId(1L);
    }

    // PU-27: Consultar restaurante sin reseñas
    @Test
    void obtenerResenasDeRestauranteSinResenas() {

        when(restauranteRepository.existsById(1L))
                .thenReturn(true);

        when(resenaRepository.findByRestauranteId(1L))
                .thenReturn(List.of());

        List<ResenaResponse> resultado =
                resenaService.obtenerResenasRestaurante(1L);

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verify(restauranteRepository).existsById(1L);
        verify(resenaRepository).findByRestauranteId(1L);
    }

    // PU-28: Consultar restaurante inexistente
    @Test
    void obtenerResenasDeRestauranteInexistente() {

        when(restauranteRepository.existsById(1L))
                .thenReturn(false);

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> resenaService.obtenerResenasRestaurante(1L)
        );

        assertEquals("El restaurante no existe",
                excepcion.getMessage());

        verify(restauranteRepository).existsById(1L);

        verifyNoInteractions(resenaRepository);
    }
}