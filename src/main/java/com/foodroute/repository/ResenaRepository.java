package com.foodroute.repository;

import com.foodroute.model.Resena;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ResenaRepository
        extends JpaRepository<Resena, Long> {

    List<Resena> findByRestauranteId(Long restauranteId);

    List<Resena> findByUsuarioIdOrderByFechaPublicacionDesc(
            Long usuarioId);

    boolean existsByRestauranteId(Long restauranteId);
}