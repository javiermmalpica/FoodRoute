
package com.foodroute.repository;

import com.foodroute.model.Restaurante;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RestauranteRepository
        extends JpaRepository<Restaurante, Long> {

}
