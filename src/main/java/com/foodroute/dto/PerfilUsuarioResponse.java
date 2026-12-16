package com.foodroute.dto;

import java.time.LocalDateTime;

public record PerfilUsuarioResponse(
        Long id,
        String nombre,
        String email,
        String ciudad,
        LocalDateTime fechaRegistro
) {
}