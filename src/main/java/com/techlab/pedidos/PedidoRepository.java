package com.techlab.pedidos;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

  List<Pedido> findByClienteDni(String clienteDni);

  List<Pedido> findByEstado(EstadoPedido estado);
}
