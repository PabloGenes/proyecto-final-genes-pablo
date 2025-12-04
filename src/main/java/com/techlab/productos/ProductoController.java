package com.techlab.productos;

import com.techlab.productos.dto.ProductoSolicitud;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

  private final ProductoService productoService;

  public ProductoController(ProductoService productoService) {
    this.productoService = productoService;
  }

  @PostMapping
  public Producto crear(@Valid @RequestBody ProductoSolicitud solicitud) {
    return productoService.crear(solicitud);
  }

  @GetMapping
  public List<Producto> listar(
      @RequestParam(required = false, defaultValue = "") String nombre,
      @RequestParam(required = false) Long categoriaId) {
    return productoService.listar(nombre, categoriaId);
  }

  @GetMapping("/{id}")
  public Producto buscar(@PathVariable Long id) {
    return productoService.obtenerActivo(id);
  }

  @PutMapping("/{id}")
  public Producto actualizar(@PathVariable Long id, @Valid @RequestBody ProductoSolicitud solicitud) {
    return productoService.actualizar(id, solicitud);
  }

  @DeleteMapping("/{id}")
  public Producto eliminar(@PathVariable Long id) {
    return productoService.eliminar(id);
  }
}
