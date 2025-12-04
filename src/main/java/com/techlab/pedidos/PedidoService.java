package com.techlab.pedidos;

import com.techlab.excepciones.RecursoNoEncontradoException;
import com.techlab.pedidos.dto.LineaPedidoSolicitud;
import com.techlab.pedidos.dto.PedidoSolicitud;
import com.techlab.productos.Producto;
import com.techlab.productos.ProductoService;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class PedidoService {

  private final PedidoRepository pedidoRepository;
  private final ProductoService productoService;

  public PedidoService(PedidoRepository pedidoRepository, ProductoService productoService) {
    this.pedidoRepository = pedidoRepository;
    this.productoService = productoService;
  }

  public Pedido crear(PedidoSolicitud solicitud) {
    Pedido pedido = new Pedido();
    pedido.setClienteId(null);
    pedido.setClienteDni(solicitud.clienteDni());
    pedido.setClienteNombre(solicitud.clienteNombre());
    pedido.setClienteCorreo(solicitud.clienteCorreo());
    pedido.setClienteTelefono(solicitud.clienteTelefono());

    for (LineaPedidoSolicitud lineaSolicitud : solicitud.lineas()) {
      Producto producto = productoService.descontarStock(lineaSolicitud.productoId(), lineaSolicitud.cantidad());

      LineaPedido linea = new LineaPedido();
      linea.setProducto(producto);
      linea.setCantidad(lineaSolicitud.cantidad());
      linea.setPrecioUnitario(producto.precioFinal());
      pedido.agregarLinea(linea);
    }

    pedido.setEstado(EstadoPedido.PENDIENTE);
    return pedidoRepository.save(pedido);
  }

  public List<Pedido> listar(EstadoPedido estado) {
    if (estado != null) {
      return pedidoRepository.findByEstado(estado);
    }
    return pedidoRepository.findAll();
  }

  public List<Pedido> listarPorCliente(String clienteDni) {
    return pedidoRepository.findByClienteDni(clienteDni);
  }

  public Pedido buscarPorId(Long id) {
    Optional<Pedido> pedido = pedidoRepository.findById(id);
    if (pedido.isEmpty()) {
      throw new RecursoNoEncontradoException("Pedido no encontrado");
    }
    return pedido.get();
  }

  public Pedido actualizarEstado(Long id, EstadoPedido estado) {
    Pedido pedido = buscarPorId(id);
    EstadoPedido estadoAnterior = pedido.getEstado();
    pedido.setEstado(estado);

    if (estado == EstadoPedido.CANCELADO && estadoAnterior != EstadoPedido.CANCELADO) {
      pedido.getLineas().forEach(linea -> productoService.reponerStock(linea.getProducto().getId(), linea.getCantidad()));
    }

    return pedidoRepository.save(pedido);
  }
}
