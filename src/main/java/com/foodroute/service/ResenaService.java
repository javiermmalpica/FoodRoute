
package com.foodroute.service;

import com.foodroute.dto.CrearResenaRequest;
import com.foodroute.model.Resena;
import com.foodroute.model.Restaurante;
import com.foodroute.model.Usuario;
import com.foodroute.repository.ResenaRepository;
import com.foodroute.repository.RestauranteRepository;
import com.foodroute.repository.UsuarioRepository;

import org.springframework.stereotype.Service;
import com.foodroute.dto.ResenaResponse;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;
import com.foodroute.dto.ResenaPropiaResponse;

import com.foodroute.model.RolUsuario;
import org.springframework.security.access.AccessDeniedException;

@Service
public class ResenaService {

    private final ResenaRepository resenaRepository;
    private final RestauranteRepository restauranteRepository;
    private final UsuarioRepository usuarioRepository;

    public ResenaService(
            ResenaRepository resenaRepository,
            RestauranteRepository restauranteRepository,
            UsuarioRepository usuarioRepository) {

        this.resenaRepository = resenaRepository;
        this.restauranteRepository = restauranteRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public Long crearResena(
            CrearResenaRequest datos,
            Long usuarioId) {

        if (datos == null || usuarioId == null ||
                datos.getRestauranteId() == null ||
                datos.getPuntuacion() == null) {
            throw new IllegalArgumentException(
                    "Faltan datos obligatorios");
        }

        int puntuacion = datos.getPuntuacion();

        if (puntuacion < 1 || puntuacion > 5) {
            throw new IllegalArgumentException(
                    "La puntuación debe estar entre 1 y 5");
        }

        String comentario = datos.getComentario();

        if (comentario != null) {
            comentario = comentario.trim();
        }

        if (comentario != null && comentario.length() > 1000) {
            throw new IllegalArgumentException(
                    "El comentario no puede superar 1000 caracteres");
        }

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El usuario no existe"));

        // Comprobar que el usuario tiene permiso para publicar reseñas
        if (usuario.getRol() != RolUsuario.USUARIO) {
            throw new AccessDeniedException(
                    "Solo los usuarios particulares pueden publicar reseñas");
        }

        Restaurante restaurante = restauranteRepository
                .findById(datos.getRestauranteId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "El restaurante no existe"));


        Resena resena = new Resena();

        resena.setUsuario(usuario);
        resena.setRestaurante(restaurante);
        resena.setPuntuacion(puntuacion);
        resena.setComentario(comentario);

        Resena guardada = resenaRepository.save(resena);

        return guardada.getId();
    }


    @Transactional(readOnly = true)
    public List<ResenaResponse> obtenerResenasRestaurante(
            Long restauranteId) {

        if (!restauranteRepository.existsById(restauranteId)) {
            throw new IllegalArgumentException(
                    "El restaurante no existe");
        }

        return resenaRepository
                .findByRestauranteId(restauranteId)
                .stream()
                .map(resena -> new ResenaResponse(
                        resena.getId(),
                        resena.getUsuario().getNombre(),
                        resena.getRestaurante().getId(),
                        resena.getPuntuacion(),
                        resena.getComentario(),
                        resena.getFechaPublicacion()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ResenaPropiaResponse> obtenerResenasPropias(
            Long usuarioId) {

        // Validar el identificador del usuario
        if (usuarioId == null) {
            throw new IllegalArgumentException(
                    "El identificador del usuario es obligatorio");
        }

        // Comprobar que el usuario existe
        if (!usuarioRepository.existsById(usuarioId)) {
            throw new IllegalArgumentException(
                    "El usuario no existe");
        }

        // Recuperar y convertir las reseñas propias
        return resenaRepository
                .findByUsuarioIdOrderByFechaPublicacionDesc(usuarioId)
                .stream()
                .map(resena -> new ResenaPropiaResponse(
                        resena.getId(),
                        resena.getRestaurante().getId(),
                        resena.getRestaurante().getNombre(),
                        resena.getPuntuacion(),
                        resena.getComentario(),
                        resena.getFechaPublicacion()
                ))
                .toList();
    }

}
