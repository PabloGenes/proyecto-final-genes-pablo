package com.techlab.productos;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("TECNOLOGICO")
public class ProductoTecnologico extends Producto {

  private int garantiaMeses;

  public int getGarantiaMeses() {
    return garantiaMeses;
  }

  public void setGarantiaMeses(int garantiaMeses) {
    this.garantiaMeses = garantiaMeses;
  }

  @Override
  public double precioFinal() {
    if (garantiaMeses > 12) {
      return getPrecio() * 1.05;
    }
    return getPrecio();
  }
}
