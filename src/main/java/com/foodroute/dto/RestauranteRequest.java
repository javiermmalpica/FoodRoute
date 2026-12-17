package com.foodroute.dto;

public record RestauranteRequest(
        String nombre,
        String ciudad,
        String categoria,
        String descripcion,
        String direccion
) {
}