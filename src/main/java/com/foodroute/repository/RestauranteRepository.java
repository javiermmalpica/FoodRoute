package com.foodroute.repository;

import com.foodroute.model.Restaurante;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RestauranteRepository
        extends JpaRepository<Restaurante, Long> {

    List<Restaurante> findByPropietarioIdOrderByNombreAsc(
            Long propietarioId);

    Optional<Restaurante> findByIdAndPropietarioId(
            Long id, Long propietarioId);
}