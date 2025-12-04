package com.techlab.pedidos.dto;

import com.techlab.pedidos.EstadoPedido;
import jakarta.validation.constraints.NotNull;

public record EstadoPedidoSolicitud(
    @NotNull EstadoPedido estado
) {
}
