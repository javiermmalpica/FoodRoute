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

import com.foodroute.dto.ResenaPropiaResponse;

import com.foodroute.model.RolUsuario;
import org.springframework.security.access.AccessDeniedException;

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
        usuario.setRol(RolUsuario.USUARIO);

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

        Usuario usuario = new Usuario();
        usuario.setRol(RolUsuario.USUARIO);

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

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
    // PRUEBAS DEL MÓDULO DE RESEÑAS PROPIAS

    // RP-01: Consultar las reseñas propias correctamente
    @Test
    void obtenerResenasPropiasCorrectamente() {

        // 1. Preparar el restaurante simulado
        Restaurante restaurante = mock(Restaurante.class);

        when(restaurante.getId()).thenReturn(2L);
        when(restaurante.getNombre())
                .thenReturn("El Rincón del Tapeo");

        // 2. Preparar la fecha de publicación
        LocalDateTime fecha = LocalDateTime.of(
                2026, 12, 16, 18, 30);

        // 3. Preparar la reseña simulada
        Resena resena = mock(Resena.class);

        when(resena.getId()).thenReturn(10L);
        when(resena.getRestaurante()).thenReturn(restaurante);
        when(resena.getPuntuacion()).thenReturn(4);
        when(resena.getComentario())
                .thenReturn("Muy buena experiencia");
        when(resena.getFechaPublicacion()).thenReturn(fecha);

        // 4. Configurar los repositorios simulados
        when(usuarioRepository.existsById(1L))
                .thenReturn(true);

        when(resenaRepository
                .findByUsuarioIdOrderByFechaPublicacionDesc(1L))
                .thenReturn(List.of(resena));

        // 5. Ejecutar el método
        List<ResenaPropiaResponse> resultado =
                resenaService.obtenerResenasPropias(1L);

        // 6. Comprobar la lista devuelta
        assertNotNull(resultado);
        assertEquals(1, resultado.size());

        // 7. Comprobar los campos del DTO
        ResenaPropiaResponse respuesta = resultado.get(0);

        assertEquals(10L, respuesta.id());
        assertEquals(2L, respuesta.restauranteId());
        assertEquals("El Rincón del Tapeo",
                respuesta.nombreRestaurante());
        assertEquals(4, respuesta.puntuacion());
        assertEquals("Muy buena experiencia",
                respuesta.comentario());
        assertEquals(fecha, respuesta.fechaPublicacion());

        // 8. Verificar las llamadas a los repositorios
        verify(usuarioRepository).existsById(1L);

        verify(resenaRepository)
                .findByUsuarioIdOrderByFechaPublicacionDesc(1L);

        verifyNoInteractions(restauranteRepository);
    }

    // RP-02: Consultar reseñas propias con identificador nulo
    @Test
    void obtenerResenasPropiasConIdNulo() {

        // 1. Ejecutar y comprobar la excepción
        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> resenaService.obtenerResenasPropias(null)
        );

        // 2. Comprobar el mensaje de error
        assertEquals(
                "El identificador del usuario es obligatorio",
                excepcion.getMessage()
        );

        // 3. Comprobar que no se accede a los repositorios
        verifyNoInteractions(
                usuarioRepository,
                resenaRepository,
                restauranteRepository
        );
    }

    // RP-03: Consultar reseñas propias de usuario inexistente
    @Test
    void obtenerResenasPropiasDeUsuarioInexistente() {

        // 1. Simular que el usuario no existe
        when(usuarioRepository.existsById(999L))
                .thenReturn(false);

        // 2. Ejecutar y comprobar la excepción
        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> resenaService.obtenerResenasPropias(999L)
        );

        // 3. Comprobar el mensaje de error
        assertEquals(
                "El usuario no existe",
                excepcion.getMessage()
        );

        // 4. Verificar la consulta al repositorio de usuarios
        verify(usuarioRepository).existsById(999L);

        // 5. Comprobar que no se consultan otros repositorios
        verifyNoInteractions(
                resenaRepository,
                restauranteRepository
        );
    }

    // RP-04: Consultar un usuario sin reseñas
    @Test
    void obtenerResenasPropiasDeUsuarioSinResenas() {

        // 1. Simular que el usuario existe
        when(usuarioRepository.existsById(1L))
                .thenReturn(true);

        // 2. Simular que no tiene reseñas
        when(resenaRepository
                .findByUsuarioIdOrderByFechaPublicacionDesc(1L))
                .thenReturn(List.of());

        // 3. Ejecutar el método
        List<ResenaPropiaResponse> resultado =
                resenaService.obtenerResenasPropias(1L);

        // 4. Comprobar que la lista está vacía
        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        // 5. Verificar las llamadas a los repositorios
        verify(usuarioRepository).existsById(1L);

        verify(resenaRepository)
                .findByUsuarioIdOrderByFechaPublicacionDesc(1L);

        verifyNoInteractions(restauranteRepository);
    }

    // RP-05: Consultar varias reseñas conservando el orden
    @Test
    void obtenerResenasPropiasOrdenadasPorFecha() {

        // 1. Preparar el restaurante simulado
        Restaurante restaurante = mock(Restaurante.class);

        when(restaurante.getId()).thenReturn(2L);
        when(restaurante.getNombre())
                .thenReturn("El Rincón del Tapeo");

        // 2. Preparar las fechas
        LocalDateTime fechaReciente =
                LocalDateTime.of(2026, 12, 16, 19, 0);

        LocalDateTime fechaAntigua =
                LocalDateTime.of(2026, 12, 15, 18, 0);

        // 3. Preparar la reseña más reciente
        Resena resenaReciente = mock(Resena.class);

        when(resenaReciente.getId()).thenReturn(20L);
        when(resenaReciente.getRestaurante())
                .thenReturn(restaurante);
        when(resenaReciente.getPuntuacion()).thenReturn(5);
        when(resenaReciente.getComentario())
                .thenReturn("Excelente experiencia");
        when(resenaReciente.getFechaPublicacion())
                .thenReturn(fechaReciente);

        // 4. Preparar la reseña más antigua
        Resena resenaAntigua = mock(Resena.class);

        when(resenaAntigua.getId()).thenReturn(10L);
        when(resenaAntigua.getRestaurante())
                .thenReturn(restaurante);
        when(resenaAntigua.getPuntuacion()).thenReturn(4);
        when(resenaAntigua.getComentario())
                .thenReturn("Muy buen restaurante");
        when(resenaAntigua.getFechaPublicacion())
                .thenReturn(fechaAntigua);

        // 5. Configurar los repositorios simulados
        when(usuarioRepository.existsById(1L))
                .thenReturn(true);

        when(resenaRepository
                .findByUsuarioIdOrderByFechaPublicacionDesc(1L))
                .thenReturn(List.of(resenaReciente, resenaAntigua));

        // 6. Ejecutar el método
        List<ResenaPropiaResponse> resultado =
                resenaService.obtenerResenasPropias(1L);

        // 7. Comprobar el tamaño y el orden
        assertNotNull(resultado);
        assertEquals(2, resultado.size());

        assertEquals(20L, resultado.get(0).id());
        assertEquals(10L, resultado.get(1).id());

        assertEquals(fechaReciente,
                resultado.get(0).fechaPublicacion());

        assertEquals(fechaAntigua,
                resultado.get(1).fechaPublicacion());

        assertTrue(resultado.get(0).fechaPublicacion()
                .isAfter(resultado.get(1).fechaPublicacion()));

        // 8. Verificar las llamadas a los repositorios
        verify(usuarioRepository).existsById(1L);

        verify(resenaRepository)
                .findByUsuarioIdOrderByFechaPublicacionDesc(1L);

        verifyNoInteractions(restauranteRepository);
    }

    // PRUEBAS DE AUTORIZACIÓN DE ROLES

    @Test
    void crearResenaConRolUsuario() {

        // 1. Preparar los datos
        CrearResenaRequest datos = crearDatosValidos();

        prepararGuardadoCorrecto();

        // 2. Ejecutar el método
        Long resultado = resenaService.crearResena(datos, 1L);

        // 3. Capturar la reseña enviada al repositorio
        ArgumentCaptor<Resena> captor =
                ArgumentCaptor.forClass(Resena.class);

        verify(resenaRepository).save(captor.capture());

        // 4. Comprobar el resultado y el rol del autor
        assertEquals(1L, resultado);

        assertEquals(
                RolUsuario.USUARIO,
                captor.getValue().getUsuario().getRol()
        );

        verify(usuarioRepository).findById(1L);
        verify(restauranteRepository).findById(1L);
    }

    @Test
    void crearResenaConRolEstablecimiento() {

        // 1. Preparar los datos
        CrearResenaRequest datos = crearDatosValidos();

        Usuario usuario = new Usuario();
        usuario.setRol(RolUsuario.ESTABLECIMIENTO);

        // 2. Simular la recuperación del usuario
        when(usuarioRepository.findById(2L))
                .thenReturn(Optional.of(usuario));

        // 3. Comprobar que se deniega el acceso
        AccessDeniedException excepcion = assertThrows(
                AccessDeniedException.class,
                () -> resenaService.crearResena(datos, 2L)
        );

        // 4. Comprobar el mensaje de error
        assertEquals(
                "Solo los usuarios particulares pueden publicar reseñas",
                excepcion.getMessage()
        );

        // 5. Verificar que no se almacena ninguna reseña
        verify(usuarioRepository).findById(2L);

        verifyNoInteractions(
                restauranteRepository,
                resenaRepository
        );
    }

    @Test
    void crearResenaConRolNulo() {

        // 1. Preparar los datos
        CrearResenaRequest datos = crearDatosValidos();

        Usuario usuario = new Usuario();
        usuario.setRol(null);

        // 2. Simular un usuario sin rol válido
        when(usuarioRepository.findById(3L))
                .thenReturn(Optional.of(usuario));

        // 3. Comprobar que se deniega el acceso
        AccessDeniedException excepcion = assertThrows(
                AccessDeniedException.class,
                () -> resenaService.crearResena(datos, 3L)
        );

        // 4. Comprobar el mensaje de error
        assertEquals(
                "Solo los usuarios particulares pueden publicar reseñas",
                excepcion.getMessage()
        );

        // 5. Verificar que no se almacena ninguna reseña
        verify(usuarioRepository).findById(3L);

        verifyNoInteractions(
                restauranteRepository,
                resenaRepository
        );
    }
}