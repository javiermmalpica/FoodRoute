
package com.foodroute.service;

import com.foodroute.dto.RegistroUsuarioRequest;
import com.foodroute.model.Usuario;
import com.foodroute.repository.UsuarioRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import com.foodroute.dto.LoginUsuarioRequest;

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

        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setEmail(email);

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

}
