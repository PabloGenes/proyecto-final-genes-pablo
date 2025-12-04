package com.techlab.pedidos.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

public record PedidoSolicitud(
    @NotBlank @Pattern(regexp = "\\d{7,12}") String clienteDni,
    @NotBlank @Size(min = 2, max = 80) String clienteNombre,
    @NotBlank @Email String clienteCorreo,
    @NotBlank @Pattern(regexp = "[+\\d\\s-]{6,20}") String clienteTelefono,
    @NotEmpty List<LineaPedidoSolicitud> lineas
) {
}
