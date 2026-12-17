package com.foodroute.service;

import com.foodroute.repository.RestauranteRepository;
import com.foodroute.repository.UsuarioRepository;
import com.foodroute.repository.ResenaRepository;
import org.springframework.stereotype.Service;

import com.foodroute.model.Usuario;
import com.foodroute.model.RolUsuario;
import org.springframework.security.access.AccessDeniedException;

import com.foodroute.dto.RestauranteRequest;

import com.foodroute.model.Restaurante;
import com.foodroute.dto.RestauranteResponse;

import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;

@Service
public class RestauranteService {

    private final RestauranteRepository restauranteRepository;
    private final UsuarioRepository usuarioRepository;
    private final ResenaRepository resenaRepository;

    public RestauranteService(
            RestauranteRepository restauranteRepository,
            UsuarioRepository usuarioRepository,
            ResenaRepository resenaRepository) {

        this.restauranteRepository = restauranteRepository;
        this.usuarioRepository = usuarioRepository;
        this.resenaRepository = resenaRepository;
    }

    // Comprobar que el usuario existe y tiene permisos de establecimiento
    private Usuario validarEstablecimiento(Long usuarioId) {

        if (usuarioId == null) {
            throw new IllegalArgumentException(
                    "El identificador del usuario es obligatorio");
        }

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El usuario no existe"));

        if (usuario.getRol() != RolUsuario.ESTABLECIMIENTO) {
            throw new AccessDeniedException(
                    "Solo los establecimientos pueden gestionar restaurantes");
        }

        return usuario;
    }

    // Validar y normalizar los datos del restaurante
    private RestauranteRequest validarDatosRestaurante(
            RestauranteRequest datos) {

        if (datos == null || datos.nombre() == null ||
                datos.ciudad() == null || datos.categoria() == null) {

            throw new IllegalArgumentException(
                    "El nombre, la ciudad y la categoría son obligatorios");
        }

        String nombre = datos.nombre().trim();
        String ciudad = datos.ciudad().trim();
        String categoria = datos.categoria().trim();

        if (nombre.isEmpty() || nombre.length() > 100) {
            throw new IllegalArgumentException(
                    "El nombre debe tener entre 1 y 100 caracteres");
        }

        if (ciudad.isEmpty() || ciudad.length() > 100) {
            throw new IllegalArgumentException(
                    "La ciudad debe tener entre 1 y 100 caracteres");
        }

        if (categoria.isEmpty() || categoria.length() > 100) {
            throw new IllegalArgumentException(
                    "La categoría debe tener entre 1 y 100 caracteres");
        }

        String descripcion = datos.descripcion();

        if (descripcion != null) {

            descripcion = descripcion.trim();

            if (descripcion.length() > 2000) {
                throw new IllegalArgumentException(
                        "La descripción no puede superar 2000 caracteres");
            }

            if (descripcion.isEmpty()) {
                descripcion = null;
            }
        }

        String direccion = datos.direccion();

        if (direccion != null) {

            direccion = direccion.trim();

            if (direccion.length() > 200) {
                throw new IllegalArgumentException(
                        "La dirección no puede superar 200 caracteres");
            }

            if (direccion.isEmpty()) {
                direccion = null;
            }
        }

        return new RestauranteRequest(
                nombre,
                ciudad,
                categoria,
                descripcion,
                direccion
        );
    }

    // Convertir la entidad Restaurante en un DTO de respuesta
    private RestauranteResponse convertirAResponse(
            Restaurante restaurante) {

        return new RestauranteResponse(
                restaurante.getId(),
                restaurante.getNombre(),
                restaurante.getCiudad(),
                restaurante.getCategoria(),
                restaurante.getDescripcion(),
                restaurante.getDireccion()
        );
    }

    // Crear un restaurante asociado al establecimiento autenticado
    @Transactional
    public RestauranteResponse crearRestaurante(
            RestauranteRequest datos,
            Long usuarioId) {

        // 1. Comprobar los permisos del establecimiento
        Usuario propietario = validarEstablecimiento(usuarioId);

        // 2. Validar y normalizar los datos recibidos
        RestauranteRequest datosValidados =
                validarDatosRestaurante(datos);

        // 3. Crear la entidad Restaurante
        Restaurante restaurante = new Restaurante();

        restaurante.setNombre(datosValidados.nombre());
        restaurante.setCiudad(datosValidados.ciudad());
        restaurante.setCategoria(datosValidados.categoria());
        restaurante.setDescripcion(datosValidados.descripcion());
        restaurante.setDireccion(datosValidados.direccion());

        // 4. Asignar el propietario autenticado
        restaurante.setPropietario(propietario);

        // 5. Guardar el restaurante en MySQL
        Restaurante guardado =
                restauranteRepository.save(restaurante);

        // 6. Devolver los datos del restaurante creado
        return convertirAResponse(guardado);
    }

    // Consultar los restaurantes del establecimiento autenticado
    @Transactional(readOnly = true)
    public List<RestauranteResponse> obtenerRestaurantesPropios(
            Long usuarioId) {

        // 1. Comprobar los permisos del establecimiento
        validarEstablecimiento(usuarioId);

        // 2. Consultar únicamente sus restaurantes
        return restauranteRepository
                .findByPropietarioIdOrderByNombreAsc(usuarioId)
                .stream()
                .map(this::convertirAResponse)
                .toList();
    }

    // Comprobar que el restaurante pertenece al propietario autenticado
    private Restaurante obtenerRestaurantePropio(
            Long restauranteId,
            Long propietarioId) {

        if (restauranteId == null || restauranteId <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del restaurante no es válido");
        }

        return restauranteRepository
                .findByIdAndPropietarioId(
                        restauranteId, propietarioId)
                .orElseThrow(() -> new AccessDeniedException(
                        "No tienes permisos para gestionar este restaurante"));
    }

    // Actualizar un restaurante del establecimiento autenticado
    @Transactional
    public RestauranteResponse actualizarRestaurante(
            Long restauranteId,
            RestauranteRequest datos,
            Long usuarioId) {

        // 1. Comprobar los permisos del establecimiento
        validarEstablecimiento(usuarioId);

        // 2. Comprobar que el restaurante le pertenece
        Restaurante restaurante =
                obtenerRestaurantePropio(restauranteId, usuarioId);

        // 3. Validar y normalizar los nuevos datos
        RestauranteRequest datosValidados =
                validarDatosRestaurante(datos);

        // 4. Actualizar los campos del restaurante
        restaurante.setNombre(datosValidados.nombre());
        restaurante.setCiudad(datosValidados.ciudad());
        restaurante.setCategoria(datosValidados.categoria());
        restaurante.setDescripcion(datosValidados.descripcion());
        restaurante.setDireccion(datosValidados.direccion());

        // 5. Guardar los cambios en MySQL
        Restaurante actualizado =
                restauranteRepository.save(restaurante);

        // 6. Devolver los datos actualizados
        return convertirAResponse(actualizado);
    }

    // Eliminar un restaurante propio que no tenga reseñas asociadas
    @Transactional
    public void eliminarRestaurante(
            Long restauranteId,
            Long usuarioId) {

        // 1. Comprobar los permisos del establecimiento
        validarEstablecimiento(usuarioId);

        // 2. Comprobar que el restaurante le pertenece
        Restaurante restaurante =
                obtenerRestaurantePropio(restauranteId, usuarioId);

        // 3. Comprobar si tiene reseñas asociadas
        if (resenaRepository.existsByRestauranteId(restauranteId)) {
            throw new IllegalStateException(
                    "No se puede eliminar un restaurante con reseñas asociadas");
        }

        // 4. Eliminar el restaurante de MySQL
        try {
            restauranteRepository.delete(restaurante);
            restauranteRepository.flush();

        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException(
                    "No se puede eliminar el restaurante porque tiene datos asociados", e);
        }
    }
}