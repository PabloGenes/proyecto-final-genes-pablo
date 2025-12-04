package com.techlab.productos.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ProductoSolicitud(
    @NotBlank String nombre,
    String descripcion,
    @NotBlank String marca,
    @NotBlank String modelo,
    @NotNull Long categoriaId,
    @Positive double precio,
    @Min(0) int stock,
    String imagenUrl,
    @Min(0) Integer garantiaMeses
) {
}
