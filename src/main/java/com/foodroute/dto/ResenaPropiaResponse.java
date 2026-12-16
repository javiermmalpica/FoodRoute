package com.foodroute.dto;

import java.time.LocalDateTime;

public record ResenaPropiaResponse(
        Long id,
        Long restauranteId,
        String nombreRestaurante,
        Integer puntuacion,
        String comentario,
        LocalDateTime fechaPublicacion
) {
}