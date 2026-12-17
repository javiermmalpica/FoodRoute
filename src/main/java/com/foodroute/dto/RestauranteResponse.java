package com.foodroute.dto;

public record RestauranteResponse(
        Long id,
        String nombre,
        String ciudad,
        String categoria,
        String descripcion,
        String direccion
) {
}