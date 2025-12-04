package com.techlab.productos.dto;

import jakarta.validation.constraints.NotBlank;

public record CategoriaSolicitud(
    @NotBlank String nombre,
    String descripcion
) {
}
