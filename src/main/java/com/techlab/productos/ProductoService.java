package com.techlab.productos;

import com.techlab.excepciones.RecursoNoEncontradoException;
import com.techlab.excepciones.StockInsuficienteException;
import com.techlab.excepciones.ValidacionException;
import com.techlab.productos.dto.ProductoSolicitud;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class ProductoService {

  private final ProductoRepository productoRepository;
  private final CategoriaService categoriaService;

  public ProductoService(ProductoRepository productoRepository, CategoriaService categoriaService) {
    this.productoRepository = productoRepository;
    this.categoriaService = categoriaService;
  }

  public Producto crear(ProductoSolicitud solicitud) {
    Categoria categoria = categoriaService.buscarPorId(solicitud.categoriaId());
    Producto producto = new ProductoTecnologico();
    producto.setEliminado(false);
    asignarDatos(producto, solicitud, categoria);
    return productoRepository.save(producto);
  }

  public Producto actualizar(Long id, ProductoSolicitud solicitud) {
    Categoria categoria = categoriaService.buscarPorId(solicitud.categoriaId());
    Producto producto = obtenerActivo(id);
    asignarDatos(producto, solicitud, categoria);
    return productoRepository.save(producto);
  }

  public Producto obtenerActivo(Long id) {
    Optional<Producto> producto = productoRepository.findById(id);
    if (producto.isEmpty() || producto.get().isEliminado()) {
      throw new RecursoNoEncontradoException("Producto no encontrado");
    }
    return producto.get();
  }

  public List<Producto> listar(String nombre, Long categoriaId) {
    boolean tieneNombre = nombre != null && !nombre.isBlank();
    if (categoriaId != null && tieneNombre) {
      return productoRepository.findByCategoriaIdAndNombreContainingIgnoreCaseAndEliminadoFalse(categoriaId, nombre);
    }
    if (categoriaId != null) {
      return productoRepository.findByCategoriaIdAndEliminadoFalse(categoriaId);
    }
    if (tieneNombre) {
      return productoRepository.findByNombreContainingIgnoreCaseAndEliminadoFalse(nombre);
    }
    return productoRepository.findByEliminadoFalse();
  }

  public Producto eliminar(Long id) {
    Producto producto = obtenerActivo(id);
    producto.setEliminado(true);
    return productoRepository.save(producto);
  }

  public Producto descontarStock(Long productoId, int cantidad) {
    if (cantidad <= 0) {
      throw new ValidacionException("La cantidad debe ser mayor a cero");
    }
    Producto producto = obtenerActivo(productoId);
    if (producto.getStock() < cantidad) {
      throw new StockInsuficienteException("Stock insuficiente para el producto " + producto.getNombre());
    }
    producto.setStock(producto.getStock() - cantidad);
    return productoRepository.save(producto);
  }

  public void reponerStock(Long productoId, int cantidad) {
    if (cantidad <= 0) {
      throw new ValidacionException("La cantidad debe ser mayor a cero");
    }
    Producto producto = obtenerActivo(productoId);
    producto.setStock(producto.getStock() + cantidad);
    productoRepository.save(producto);
  }

  private void asignarDatos(Producto producto, ProductoSolicitud solicitud, Categoria categoria) {
    producto.setNombre(solicitud.nombre().trim());
    producto.setDescripcion(solicitud.descripcion());
    producto.setMarca(solicitud.marca().trim());
    producto.setModelo(solicitud.modelo().trim());
    producto.setPrecio(solicitud.precio());
    producto.setStock(solicitud.stock());
    producto.setImagenUrl(solicitud.imagenUrl());
    producto.setCategoria(categoria);

    if (producto instanceof ProductoTecnologico tecnologico) {
      int garantia = solicitud.garantiaMeses() != null ? solicitud.garantiaMeses() : 12;
      tecnologico.setGarantiaMeses(garantia);
    }
  }
}
