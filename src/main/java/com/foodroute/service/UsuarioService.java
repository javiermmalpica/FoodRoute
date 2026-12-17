
package com.foodroute.service;

import com.foodroute.dto.RegistroUsuarioRequest;
import com.foodroute.model.Usuario;
import com.foodroute.repository.UsuarioRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import com.foodroute.dto.LoginUsuarioRequest;

import com.foodroute.dto.PerfilUsuarioResponse;
import com.foodroute.dto.ActualizarPerfilRequest;
import org.springframework.transaction.annotation.Transactional;

import com.foodroute.model.RolUsuario;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Long registrarUsuario(RegistroUsuarioRequest datos) {

        if (datos == null || datos.getNombre() == null ||
                datos.getEmail() == null || datos.getPassword() == null) {
            throw new IllegalArgumentException(
                    "Todos los campos son obligatorios");
        }

        String nombre = datos.getNombre().trim();
        String email = datos.getEmail().trim().toLowerCase();
        String password = datos.getPassword();

        if (nombre.isEmpty() || nombre.length() > 100) {
            throw new IllegalArgumentException(
                    "El nombre debe tener entre 1 y 100 caracteres");
        }

        if (email.length() > 150 ||
                !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException(
                    "El correo electrónico no es válido");
        }

        if (password.length() < 8 ||
                password.length() > 72) {
            throw new IllegalArgumentException(
                    "La contraseña debe tener entre 8 y 72 caracteres");
        }

        if (usuarioRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "El correo electrónico ya está registrado");
        }
        // Validar el tipo de cuenta
        RolUsuario rol = datos.getRol();

        if (rol == null) {
            throw new IllegalArgumentException(
                    "El tipo de cuenta es obligatorio"
            );
        }
        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setEmail(email);
        usuario.setRol(rol);

        // Guardamos un hash, nunca la contraseña original
        usuario.setPasswordHash(passwordEncoder.encode(password));

        Usuario guardado = usuarioRepository.save(usuario);

        return guardado.getId();
    }

    public Long comprobarCredenciales(LoginUsuarioRequest datos) {

        if (datos == null ||
                datos.getEmail() == null ||
                datos.getPassword() == null) {
            throw new IllegalArgumentException(
                    "Correo o contraseña incorrectos");
        }

        String email = datos.getEmail().trim().toLowerCase();

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Correo o contraseña incorrectos"));

        if (!passwordEncoder.matches(
                datos.getPassword(),
                usuario.getPasswordHash())) {

            throw new IllegalArgumentException(
                    "Correo o contraseña incorrectos");
        }

        return usuario.getId();
    }

    private PerfilUsuarioResponse convertirAPerfilResponse(Usuario usuario) {

        return new PerfilUsuarioResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getEmail(),
                usuario.getCiudad(),
                usuario.getFechaRegistro()
        );
    }

    @Transactional(readOnly = true)
    public PerfilUsuarioResponse obtenerPerfil(Long usuarioId) {

        if (usuarioId == null) {
            throw new IllegalArgumentException(
                    "El identificador del usuario es obligatorio");
        }

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El usuario no existe"));

        return convertirAPerfilResponse(usuario);
    }

    @Transactional
    public PerfilUsuarioResponse actualizarPerfil(
            Long usuarioId,
            ActualizarPerfilRequest datos) {

        // Validar los datos obligatorios
        if (usuarioId == null || datos == null ||
                datos.nombre() == null) {
            throw new IllegalArgumentException(
                    "Faltan datos obligatorios");
        }

        // Normalizar el nombre
        String nombre = datos.nombre().trim();

        // Validar el nombre
        if (nombre.isEmpty() || nombre.length() > 100) {
            throw new IllegalArgumentException(
                    "El nombre debe tener entre 1 y 100 caracteres");
        }

        // Normalizar y validar la ciudad
        String ciudad = datos.ciudad();

        if (ciudad != null) {
            ciudad = ciudad.trim();

            if (ciudad.length() > 100) {
                throw new IllegalArgumentException(
                        "La ciudad no puede superar 100 caracteres");
            }

            if (ciudad.isEmpty()) {
                ciudad = null;
            }
        }

        // Buscar el usuario en la base de datos
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El usuario no existe"));

        // Actualizar los campos permitidos
        usuario.setNombre(nombre);
        usuario.setCiudad(ciudad);

        // Guardar los cambios
        Usuario actualizado = usuarioRepository.save(usuario);

        // Devolver el perfil actualizado
        return convertirAPerfilResponse(actualizado);
    }

    @Transactional(readOnly = true)
    public RolUsuario obtenerRol(Long usuarioId) {

        // 1. Validar el identificador
        if (usuarioId == null) {
            throw new IllegalArgumentException(
                    "El identificador del usuario es obligatorio");
        }

        // 2. Buscar el usuario en la base de datos
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El usuario no existe"));

        // 3. Devolver el rol del usuario
        return usuario.getRol();
    }

}
