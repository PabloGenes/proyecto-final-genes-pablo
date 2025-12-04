package com.techlab.pedidos.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record LineaPedidoSolicitud(
    @NotNull Long productoId,
    @Positive int cantidad
) {
}
