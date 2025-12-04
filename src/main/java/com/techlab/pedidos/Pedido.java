package com.techlab.pedidos;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedidos")
public class Pedido {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private Long clienteId;

  @Column(nullable = false, length = 20)
  private String clienteDni;

  @Column(nullable = false, length = 120)
  private String clienteNombre;

  @Column(nullable = false, length = 150)
  private String clienteCorreo;

  @Column(nullable = false, length = 30)
  private String clienteTelefono;
  private LocalDateTime fechaCreacion;

  @Enumerated(EnumType.STRING)
  private EstadoPedido estado = EstadoPedido.PENDIENTE;

  @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
  @JsonManagedReference
  private List<LineaPedido> lineas = new ArrayList<>();

  @PrePersist
  public void onCreate() {
    fechaCreacion = LocalDateTime.now();
  }

  public void agregarLinea(LineaPedido linea) {
    lineas.add(linea);
    linea.setPedido(this);
  }

  public double getTotal() {
    return lineas.stream().mapToDouble(LineaPedido::getSubtotal).sum();
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Long getClienteId() {
    return clienteId;
  }

  public void setClienteId(Long clienteId) {
    this.clienteId = clienteId;
  }

  public String getClienteDni() {
    return clienteDni;
  }

  public void setClienteDni(String clienteDni) {
    this.clienteDni = clienteDni;
  }

  public String getClienteNombre() {
    return clienteNombre;
  }

  public void setClienteNombre(String clienteNombre) {
    this.clienteNombre = clienteNombre;
  }

  public String getClienteCorreo() {
    return clienteCorreo;
  }

  public void setClienteCorreo(String clienteCorreo) {
    this.clienteCorreo = clienteCorreo;
  }

  public String getClienteTelefono() {
    return clienteTelefono;
  }

  public void setClienteTelefono(String clienteTelefono) {
    this.clienteTelefono = clienteTelefono;
  }

  public LocalDateTime getFechaCreacion() {
    return fechaCreacion;
  }

  public void setFechaCreacion(LocalDateTime fechaCreacion) {
    this.fechaCreacion = fechaCreacion;
  }

  public EstadoPedido getEstado() {
    return estado;
  }

  public void setEstado(EstadoPedido estado) {
    this.estado = estado;
  }

  public List<LineaPedido> getLineas() {
    return lineas;
  }

  public void setLineas(List<LineaPedido> lineas) {
    this.lineas = lineas;
  }
}
