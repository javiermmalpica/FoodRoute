
package com.foodroute.dto;

import java.time.LocalDateTime;

public record ResenaResponse(
        Long id,
        String usuario,
        Long restauranteId,
        Integer puntuacion,
        String comentario,
        LocalDateTime fechaPublicacion
) {
}
