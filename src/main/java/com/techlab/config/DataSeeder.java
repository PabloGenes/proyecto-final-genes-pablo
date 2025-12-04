package com.techlab.config;

import com.techlab.productos.Categoria;
import com.techlab.productos.CategoriaService;
import com.techlab.productos.ProductoService;
import com.techlab.productos.dto.CategoriaSolicitud;
import com.techlab.productos.dto.ProductoSolicitud;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {

  @Bean
  CommandLineRunner cargarDatos(CategoriaService categoriaService, ProductoService productoService) {
    return args -> {
      if (!productoService.listar("", null).isEmpty()) {
        return;
      }

      Categoria componente = asegurarCategoria("Componente", "Componentes internos", categoriaService);
      Categoria almacenamiento = asegurarCategoria("Almacenamiento", "Discos y unidades", categoriaService);
      Categoria periferico = asegurarCategoria("Periferico", "Perifericos y accesorios", categoriaService);
      Categoria fuente = asegurarCategoria("Fuente", "Fuentes de poder", categoriaService);

      productoService.crear(new ProductoSolicitud(
          "Placa de Video",
          "GPU dedicada",
          "NVIDIA",
          "RTX 3080",
          componente.getId(),
          599.99,
          8,
          "https://example.com/rtx3080.jpg",
          24
      ));

      productoService.crear(new ProductoSolicitud(
          "SSD NVMe 1TB",
          "Almacenamiento PCIe 4.0",
          "Samsung",
          "980 PRO",
          almacenamiento.getId(),
          149.90,
          15,
          "https://example.com/980pro.jpg",
          36
      ));

      productoService.crear(new ProductoSolicitud(
          "Teclado Mecanico",
          "Switches rojos",
          "HyperX",
          "Alloy Origins",
          periferico.getId(),
          89.50,
          20,
          "https://example.com/teclado-hx.jpg",
          12
      ));

      productoService.crear(new ProductoSolicitud(
          "Fuente 650W 80+ Bronze",
          "Fuente certificada 80+ Bronze",
          "Corsair",
          "CV650",
          fuente.getId(),
          75.00,
          12,
          "https://example.com/cv650.jpg",
          24
      ));

      productoService.crear(new ProductoSolicitud(
          "Motherboard",
          "Chipset Intel B660",
          "ASUS",
          "TUF B660M-PLUS",
          componente.getId(),
          210.00,
          7,
          "https://example.com/tufb660.jpg",
          36
      ));

      productoService.crear(new ProductoSolicitud(
          "Mouse Gamer",
          "Mouse con sensor HERO",
          "Logitech",
          "G502 Hero",
          periferico.getId(),
          59.99,
          25,
          "https://example.com/g502.jpg",
          18
      ));
    };
  }

  private Categoria asegurarCategoria(String nombre, String descripcion, CategoriaService categoriaService) {
    return categoriaService.listar().stream()
        .filter(cat -> cat.getNombre().equalsIgnoreCase(nombre))
        .findFirst()
        .orElseGet(() -> categoriaService.crear(new CategoriaSolicitud(nombre, descripcion)));
  }
}
