package com.foodroute.service;

import com.foodroute.dto.RegistroUsuarioRequest;
import com.foodroute.model.Usuario;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.foodroute.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.foodroute.dto.LoginUsuarioRequest;

import java.util.Optional;

import com.foodroute.dto.PerfilUsuarioResponse;
import com.foodroute.dto.ActualizarPerfilRequest;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertNull;

import com.foodroute.model.RolUsuario;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    private UsuarioService usuarioService;

    @BeforeEach
    void configurar() {
        usuarioService = new UsuarioService(usuarioRepository);
    }

    @Test
    void registrarUsuarioConDatosCorrectos() {

        // 1. Preparar los datos de prueba
        RegistroUsuarioRequest datos = new RegistroUsuarioRequest();
        datos.setNombre("Usuario Test");
        datos.setEmail("test@example.com");
        datos.setPassword("Password123");

        // 2. Configurar el comportamiento del repositorio simulado
        when(usuarioRepository.existsByEmail("test@example.com"))
                .thenReturn(false);

        Usuario usuarioGuardado = mock(Usuario.class);

        when(usuarioGuardado.getId()).thenReturn(1L);

        when(usuarioRepository.save(any(Usuario.class)))
                .thenReturn(usuarioGuardado);

        // 3. Ejecutar el método que queremos comprobar
        Long resultado = usuarioService.registrarUsuario(datos);

        // 4. Comprobar el resultado
        assertEquals(1L, resultado);

        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    void registrarUsuarioConDatosNulos() {

        // 1. Preparar los datos
        RegistroUsuarioRequest datos = null;

        // 2. Ejecutar y comprobar la excepción
        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.registrarUsuario(datos)
        );

        // 3. Comprobar el mensaje de error
        assertEquals("Todos los campos son obligatorios",
                excepcion.getMessage());

        // 4. Comprobar que no se accede al repositorio
        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void registrarUsuarioConNombreVacio() {

        // 1. Preparar los datos
        RegistroUsuarioRequest datos = new RegistroUsuarioRequest();
        datos.setNombre("");
        datos.setEmail("test@example.com");
        datos.setPassword("Password123");

        // 2. Ejecutar y comprobar la excepción
        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.registrarUsuario(datos)
        );

        // 3. Comprobar el mensaje de error
        assertEquals("El nombre debe tener entre 1 y 100 caracteres",
                excepcion.getMessage());

        // 4. Comprobar que no se accede al repositorio
        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void registrarUsuarioConNombreDemasiadoLargo() {

        // 1. Preparar los datos
        RegistroUsuarioRequest datos = new RegistroUsuarioRequest();
        datos.setNombre("a".repeat(101));
        datos.setEmail("test@example.com");
        datos.setPassword("Password123");

        // 2. Ejecutar y comprobar la excepción
        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.registrarUsuario(datos)
        );

        // 3. Comprobar el mensaje de error
        assertEquals("El nombre debe tener entre 1 y 100 caracteres",
                excepcion.getMessage());

        // 4. Comprobar que no se accede al repositorio
        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void registrarUsuarioConEmailInvalido() {

        // 1. Preparar los datos
        RegistroUsuarioRequest datos = new RegistroUsuarioRequest();
        datos.setNombre("Usuario Test");
        datos.setEmail("correo-invalido");
        datos.setPassword("Password123");

        // 2. Ejecutar y comprobar la excepción
        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.registrarUsuario(datos)
        );

        // 3. Comprobar el mensaje de error
        assertEquals("El correo electrónico no es válido",
                excepcion.getMessage());

        // 4. Comprobar que no se accede al repositorio
        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void registrarUsuarioConPasswordCorta() {

        // 1. Preparar los datos
        RegistroUsuarioRequest datos = new RegistroUsuarioRequest();
        datos.setNombre("Usuario Test");
        datos.setEmail("test@example.com");
        datos.setPassword("1234567");

        // 2. Ejecutar y comprobar la excepción
        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.registrarUsuario(datos)
        );

        // 3. Comprobar el mensaje de error
        assertEquals("La contraseña debe tener entre 8 y 72 caracteres",
                excepcion.getMessage());

        // 4. Comprobar que no se accede al repositorio
        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void registrarUsuarioConPasswordLarga() {

        // 1. Preparar los datos
        RegistroUsuarioRequest datos = new RegistroUsuarioRequest();
        datos.setNombre("Usuario Test");
        datos.setEmail("test@example.com");
        datos.setPassword("a".repeat(73));

        // 2. Ejecutar y comprobar la excepción
        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.registrarUsuario(datos)
        );

        // 3. Comprobar el mensaje de error
        assertEquals("La contraseña debe tener entre 8 y 72 caracteres",
                excepcion.getMessage());

        // 4. Comprobar que no se accede al repositorio
        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void registrarUsuarioConEmailDuplicado() {

        // 1. Preparar los datos
        RegistroUsuarioRequest datos = new RegistroUsuarioRequest();
        datos.setNombre("Usuario Test");
        datos.setEmail("test@example.com");
        datos.setPassword("Password123");

        // 2. Simular que el correo ya existe
        when(usuarioRepository.existsByEmail("test@example.com"))
                .thenReturn(true);

        // 3. Ejecutar y comprobar la excepción
        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.registrarUsuario(datos)
        );

        // 4. Comprobar el mensaje de error
        assertEquals("El correo electrónico ya está registrado",
                excepcion.getMessage());

        // 5. Comprobar las llamadas al repositorio
        verify(usuarioRepository).existsByEmail("test@example.com");
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void registrarUsuarioConPasswordProtegida() {

        // 1. Preparar los datos
        RegistroUsuarioRequest datos = new RegistroUsuarioRequest();
        datos.setNombre("Usuario Test");
        datos.setEmail("test@example.com");
        datos.setPassword("Password123");

        // 2. Configurar el repositorio simulado
        when(usuarioRepository.existsByEmail("test@example.com"))
                .thenReturn(false);

        Usuario usuarioGuardado = mock(Usuario.class);

        when(usuarioGuardado.getId()).thenReturn(1L);

        when(usuarioRepository.save(any(Usuario.class)))
                .thenReturn(usuarioGuardado);

        // 3. Ejecutar el registro
        usuarioService.registrarUsuario(datos);

        // 4. Capturar el usuario enviado al repositorio
        ArgumentCaptor<Usuario> captor =
                ArgumentCaptor.forClass(Usuario.class);

        verify(usuarioRepository).save(captor.capture());

        Usuario usuarioCapturado = captor.getValue();

        // 5. Comprobar que la contraseña está protegida
        String hash = usuarioCapturado.getPasswordHash();

        assertNotEquals("Password123", hash);
        assertEquals(60, hash.length());

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        assertTrue(encoder.matches("Password123", hash));
    }

    @Test
    void comprobarCredencialesCorrectas() {

        // 1. Preparar las credenciales
        LoginUsuarioRequest datos = new LoginUsuarioRequest();
        datos.setEmail("test@example.com");
        datos.setPassword("Password123");

        // 2. Preparar un usuario simulado
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        Usuario usuario = mock(Usuario.class);

        when(usuario.getId()).thenReturn(1L);

        when(usuario.getPasswordHash())
                .thenReturn(encoder.encode("Password123"));

        // 3. Simular la búsqueda del usuario
        when(usuarioRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(usuario));

        // 4. Ejecutar el método
        Long resultado = usuarioService.comprobarCredenciales(datos);

        // 5. Comprobar el resultado
        assertEquals(1L, resultado);

        verify(usuarioRepository).findByEmail("test@example.com");
    }

    @Test
    void comprobarCredencialesConUsuarioInexistente() {

        // 1. Preparar las credenciales
        LoginUsuarioRequest datos = new LoginUsuarioRequest();
        datos.setEmail("inexistente@example.com");
        datos.setPassword("Password123");

        // 2. Simular que el usuario no existe
        when(usuarioRepository.findByEmail("inexistente@example.com"))
                .thenReturn(Optional.empty());

        // 3. Ejecutar y comprobar la excepción
        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.comprobarCredenciales(datos)
        );

        // 4. Comprobar el mensaje de error
        assertEquals("Correo o contraseña incorrectos",
                excepcion.getMessage());

        // 5. Verificar la consulta al repositorio
        verify(usuarioRepository).findByEmail("inexistente@example.com");
    }

    @Test
    void comprobarCredencialesConPasswordIncorrecta() {

        // 1. Preparar las credenciales
        LoginUsuarioRequest datos = new LoginUsuarioRequest();
        datos.setEmail("test@example.com");
        datos.setPassword("PasswordIncorrecta");

        // 2. Preparar un usuario simulado
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        Usuario usuario = mock(Usuario.class);

        when(usuario.getPasswordHash())
                .thenReturn(encoder.encode("Password123"));

        // 3. Simular que el usuario existe
        when(usuarioRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(usuario));

        // 4. Ejecutar y comprobar la excepción
        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.comprobarCredenciales(datos)
        );

        // 5. Comprobar el mensaje de error
        assertEquals("Correo o contraseña incorrectos",
                excepcion.getMessage());

        // 6. Verificar la consulta al repositorio
        verify(usuarioRepository).findByEmail("test@example.com");

        verify(usuario, never()).getId();
    }

    @Test
    void comprobarCredencialesConDatosNulos() {

        // 1. Preparar las credenciales
        LoginUsuarioRequest datos = null;

        // 2. Ejecutar y comprobar la excepción
        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.comprobarCredenciales(datos)
        );

        // 3. Comprobar el mensaje de error
        assertEquals("Correo o contraseña incorrectos",
                excepcion.getMessage());

        // 4. Comprobar que no se accede al repositorio
        verifyNoInteractions(usuarioRepository);
    }

    // PRUEBAS DEL MÓDULO DE PERFILES

    @Test
    void obtenerPerfilCorrectamente() {

        // 1. Preparar los datos de prueba
        Usuario usuario = mock(Usuario.class);

        LocalDateTime fechaRegistro =
                LocalDateTime.of(2026, 12, 16, 10, 0);

        when(usuario.getId()).thenReturn(1L);
        when(usuario.getNombre()).thenReturn("Usuario Test");
        when(usuario.getEmail()).thenReturn("test@example.com");
        when(usuario.getCiudad()).thenReturn("Sevilla");
        when(usuario.getFechaRegistro()).thenReturn(fechaRegistro);

        // 2. Simular la búsqueda del usuario
        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        // 3. Ejecutar el método
        PerfilUsuarioResponse resultado =
                usuarioService.obtenerPerfil(1L);

        // 4. Comprobar los datos devueltos
        assertEquals(1L, resultado.id());
        assertEquals("Usuario Test", resultado.nombre());
        assertEquals("test@example.com", resultado.email());
        assertEquals("Sevilla", resultado.ciudad());
        assertEquals(fechaRegistro, resultado.fechaRegistro());

        // 5. Verificar las llamadas realizadas
        verify(usuarioRepository).findById(1L);
        verify(usuarioRepository, never()).save(any(Usuario.class));
        verify(usuario, never()).getPasswordHash();
    }

    @Test
    void obtenerPerfilConIdNulo() {

        // 1. Ejecutar y comprobar la excepción
        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.obtenerPerfil(null)
        );

        // 2. Comprobar el mensaje de error
        assertEquals(
                "El identificador del usuario es obligatorio",
                excepcion.getMessage()
        );

        // 3. Comprobar que no se accede al repositorio
        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void obtenerPerfilConUsuarioInexistente() {

        // 1. Simular que el usuario no existe
        when(usuarioRepository.findById(999L))
                .thenReturn(Optional.empty());

        // 2. Ejecutar y comprobar la excepción
        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.obtenerPerfil(999L)
        );

        // 3. Comprobar el mensaje de error
        assertEquals(
                "El usuario no existe",
                excepcion.getMessage()
        );

        // 4. Verificar las llamadas al repositorio
        verify(usuarioRepository).findById(999L);

        verify(usuarioRepository, never())
                .save(any(Usuario.class));
    }

    @Test
    void actualizarPerfilCorrectamente() {

        // 1. Preparar los datos de actualización
        ActualizarPerfilRequest datos =
                new ActualizarPerfilRequest(
                        "  Usuario Actualizado  ",
                        "  Huelva  "
                );

        // 2. Preparar el usuario existente
        Usuario usuario = new Usuario();

        usuario.setNombre("Usuario Original");
        usuario.setEmail("test@example.com");
        usuario.setCiudad("Sevilla");
        usuario.setPasswordHash("hashDePrueba");

        // 3. Configurar el repositorio simulado
        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(usuarioRepository.save(usuario))
                .thenReturn(usuario);

        // 4. Ejecutar la actualización
        PerfilUsuarioResponse resultado =
                usuarioService.actualizarPerfil(1L, datos);

        // 5. Comprobar los datos actualizados
        assertEquals("Usuario Actualizado", resultado.nombre());
        assertEquals("Huelva", resultado.ciudad());
        assertEquals("test@example.com", resultado.email());

        // 6. Comprobar los datos de la entidad
        assertEquals("Usuario Actualizado", usuario.getNombre());
        assertEquals("Huelva", usuario.getCiudad());

        // 7. Comprobar que los datos protegidos no cambian
        assertEquals("test@example.com", usuario.getEmail());
        assertEquals("hashDePrueba", usuario.getPasswordHash());

        // 8. Verificar las llamadas al repositorio
        verify(usuarioRepository).findById(1L);
        verify(usuarioRepository).save(usuario);
    }

    @Test
    void actualizarPerfilConIdNulo() {

        ActualizarPerfilRequest datos =
                new ActualizarPerfilRequest("Usuario Test", "Sevilla");

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.actualizarPerfil(null, datos)
        );

        assertEquals(
                "Faltan datos obligatorios",
                excepcion.getMessage()
        );

        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void actualizarPerfilConDatosNulos() {

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.actualizarPerfil(1L, null)
        );

        assertEquals(
                "Faltan datos obligatorios",
                excepcion.getMessage()
        );

        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void actualizarPerfilConNombreNulo() {

        ActualizarPerfilRequest datos =
                new ActualizarPerfilRequest(null, "Sevilla");

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.actualizarPerfil(1L, datos)
        );

        assertEquals(
                "Faltan datos obligatorios",
                excepcion.getMessage()
        );

        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void actualizarPerfilConNombreVacio() {

        ActualizarPerfilRequest datos =
                new ActualizarPerfilRequest("   ", "Sevilla");

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.actualizarPerfil(1L, datos)
        );

        assertEquals(
                "El nombre debe tener entre 1 y 100 caracteres",
                excepcion.getMessage()
        );

        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void actualizarPerfilConNombreDemasiadoLargo() {

        ActualizarPerfilRequest datos =
                new ActualizarPerfilRequest(
                        "a".repeat(101),
                        "Sevilla"
                );

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.actualizarPerfil(1L, datos)
        );

        assertEquals(
                "El nombre debe tener entre 1 y 100 caracteres",
                excepcion.getMessage()
        );

        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void actualizarPerfilConCiudadDemasiadoLarga() {

        ActualizarPerfilRequest datos =
                new ActualizarPerfilRequest(
                        "Usuario Test",
                        "a".repeat(101)
                );

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.actualizarPerfil(1L, datos)
        );

        assertEquals(
                "La ciudad no puede superar 100 caracteres",
                excepcion.getMessage()
        );

        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void actualizarPerfilConCiudadVacia() {

        // 1. Preparar los datos de actualización
        ActualizarPerfilRequest datos =
                new ActualizarPerfilRequest("Usuario Test", "   ");

        // 2. Preparar el usuario existente
        Usuario usuario = new Usuario();

        usuario.setNombre("Usuario Test");
        usuario.setEmail("test@example.com");
        usuario.setCiudad("Sevilla");

        // 3. Configurar el repositorio simulado
        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(usuarioRepository.save(usuario))
                .thenReturn(usuario);

        // 4. Ejecutar la actualización
        PerfilUsuarioResponse resultado =
                usuarioService.actualizarPerfil(1L, datos);

        // 5. Comprobar que la ciudad se elimina
        assertNull(resultado.ciudad());
        assertNull(usuario.getCiudad());

        assertEquals("Usuario Test", resultado.nombre());

        // 6. Verificar las llamadas al repositorio
        verify(usuarioRepository).findById(1L);
        verify(usuarioRepository).save(usuario);
    }

    @Test
    void actualizarPerfilConUsuarioInexistente() {

        // 1. Preparar los datos
        ActualizarPerfilRequest datos =
                new ActualizarPerfilRequest(
                        "Usuario Test",
                        "Sevilla"
                );

        // 2. Simular que el usuario no existe
        when(usuarioRepository.findById(999L))
                .thenReturn(Optional.empty());

        // 3. Ejecutar y comprobar la excepción
        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.actualizarPerfil(999L, datos)
        );

        // 4. Comprobar el mensaje de error
        assertEquals(
                "El usuario no existe",
                excepcion.getMessage()
        );

        // 5. Verificar las llamadas al repositorio
        verify(usuarioRepository).findById(999L);

        verify(usuarioRepository, never())
                .save(any(Usuario.class));
    }

    // PRUEBAS DEL SISTEMA DE ROLES

    @Test
    void registrarUsuarioConRolUsuario() {

        RegistroUsuarioRequest datos = new RegistroUsuarioRequest();
        datos.setNombre("Usuario Test");
        datos.setEmail("test@example.com");
        datos.setPassword("Password123");
        datos.setRol(RolUsuario.USUARIO);

        when(usuarioRepository.existsByEmail("test@example.com"))
                .thenReturn(false);

        Usuario usuarioGuardado = mock(Usuario.class);

        when(usuarioGuardado.getId()).thenReturn(1L);

        when(usuarioRepository.save(any(Usuario.class)))
                .thenReturn(usuarioGuardado);

        Long resultado = usuarioService.registrarUsuario(datos);

        ArgumentCaptor<Usuario> captor =
                ArgumentCaptor.forClass(Usuario.class);

        verify(usuarioRepository).save(captor.capture());

        assertEquals(1L, resultado);
        assertEquals(RolUsuario.USUARIO, captor.getValue().getRol());
    }

    @Test
    void registrarUsuarioConRolEstablecimiento() {

        RegistroUsuarioRequest datos = new RegistroUsuarioRequest();
        datos.setNombre("Establecimiento Test");
        datos.setEmail("establecimiento@example.com");
        datos.setPassword("Password123");
        datos.setRol(RolUsuario.ESTABLECIMIENTO);

        when(usuarioRepository.existsByEmail("establecimiento@example.com"))
                .thenReturn(false);

        Usuario usuarioGuardado = mock(Usuario.class);

        when(usuarioGuardado.getId()).thenReturn(2L);

        when(usuarioRepository.save(any(Usuario.class)))
                .thenReturn(usuarioGuardado);

        Long resultado = usuarioService.registrarUsuario(datos);

        ArgumentCaptor<Usuario> captor =
                ArgumentCaptor.forClass(Usuario.class);

        verify(usuarioRepository).save(captor.capture());

        assertEquals(2L, resultado);

        assertEquals(
                RolUsuario.ESTABLECIMIENTO,
                captor.getValue().getRol()
        );
    }

    @Test
    void registrarUsuarioConRolPredeterminado() {

        RegistroUsuarioRequest datos = new RegistroUsuarioRequest();
        datos.setNombre("Usuario Test");
        datos.setEmail("test@example.com");
        datos.setPassword("Password123");

        // No se especifica ningún rol

        when(usuarioRepository.existsByEmail("test@example.com"))
                .thenReturn(false);

        Usuario usuarioGuardado = mock(Usuario.class);

        when(usuarioGuardado.getId()).thenReturn(1L);

        when(usuarioRepository.save(any(Usuario.class)))
                .thenReturn(usuarioGuardado);

        usuarioService.registrarUsuario(datos);

        ArgumentCaptor<Usuario> captor =
                ArgumentCaptor.forClass(Usuario.class);

        verify(usuarioRepository).save(captor.capture());

        assertEquals(RolUsuario.USUARIO, datos.getRol());
        assertEquals(RolUsuario.USUARIO, captor.getValue().getRol());
    }

    @Test
    void registrarUsuarioConRolNulo() {

        RegistroUsuarioRequest datos = new RegistroUsuarioRequest();
        datos.setNombre("Usuario Test");
        datos.setEmail("test@example.com");
        datos.setPassword("Password123");
        datos.setRol(null);

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.registrarUsuario(datos)
        );

        assertEquals(
                "El tipo de cuenta es obligatorio",
                excepcion.getMessage()
        );

        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void obtenerRolUsuarioCorrectamente() {

        Usuario usuario = new Usuario();
        usuario.setRol(RolUsuario.USUARIO);

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        RolUsuario resultado = usuarioService.obtenerRol(1L);

        assertEquals(RolUsuario.USUARIO, resultado);

        verify(usuarioRepository).findById(1L);
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void obtenerRolEstablecimientoCorrectamente() {

        Usuario usuario = new Usuario();
        usuario.setRol(RolUsuario.ESTABLECIMIENTO);

        when(usuarioRepository.findById(2L))
                .thenReturn(Optional.of(usuario));

        RolUsuario resultado = usuarioService.obtenerRol(2L);

        assertEquals(RolUsuario.ESTABLECIMIENTO, resultado);

        verify(usuarioRepository).findById(2L);
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void obtenerRolConIdNulo() {

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.obtenerRol(null)
        );

        assertEquals(
                "El identificador del usuario es obligatorio",
                excepcion.getMessage()
        );

        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void obtenerRolConUsuarioInexistente() {

        when(usuarioRepository.findById(999L))
                .thenReturn(Optional.empty());

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.obtenerRol(999L)
        );

        assertEquals(
                "El usuario no existe",
                excepcion.getMessage()
        );

        verify(usuarioRepository).findById(999L);
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }
}