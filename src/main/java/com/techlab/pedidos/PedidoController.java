package com.techlab.pedidos;

import com.techlab.pedidos.dto.EstadoPedidoSolicitud;
import com.techlab.pedidos.dto.PedidoSolicitud;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class PedidoController {

  private final PedidoService pedidoService;

  public PedidoController(PedidoService pedidoService) {
    this.pedidoService = pedidoService;
  }

  @PostMapping("/pedidos")
  public Pedido crear(@Valid @RequestBody PedidoSolicitud solicitud) {
    return pedidoService.crear(solicitud);
  }

  @GetMapping("/pedidos")
  public List<Pedido> listar(@RequestParam(required = false) EstadoPedido estado) {
    return pedidoService.listar(estado);
  }

  @GetMapping("/pedidos/{id}")
  public Pedido buscar(@PathVariable Long id) {
    return pedidoService.buscarPorId(id);
  }

  @PutMapping("/pedidos/{id}/estado")
  public Pedido actualizarEstado(@PathVariable Long id, @Valid @RequestBody EstadoPedidoSolicitud solicitud) {
    return pedidoService.actualizarEstado(id, solicitud.estado());
  }

  @GetMapping("/usuarios/{clienteDni}/pedidos")
  public List<Pedido> pedidosPorUsuario(@PathVariable String clienteDni) {
    return pedidoService.listarPorCliente(clienteDni);
  }
}
