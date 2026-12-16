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
}