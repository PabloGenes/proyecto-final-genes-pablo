package com.techlab.productos;

import com.techlab.excepciones.RecursoNoEncontradoException;
import com.techlab.excepciones.ValidacionException;
import com.techlab.productos.dto.CategoriaSolicitud;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class CategoriaService {

  private final CategoriaRepository categoriaRepository;

  public CategoriaService(CategoriaRepository categoriaRepository) {
    this.categoriaRepository = categoriaRepository;
  }

  public Categoria crear(CategoriaSolicitud solicitud) {
    String nombre = solicitud.nombre().trim();
    verificarNombreUnico(nombre, null);

    Categoria categoria = new Categoria();
    categoria.setNombre(nombre);
    categoria.setDescripcion(solicitud.descripcion());
    return categoriaRepository.save(categoria);
  }

  public List<Categoria> listar() {
    return categoriaRepository.findAll();
  }

  public Categoria buscarPorId(Long id) {
    Optional<Categoria> categoria = categoriaRepository.findById(id);
    if (categoria.isEmpty()) {
      throw new RecursoNoEncontradoException("Categoria no encontrada");
    }
    return categoria.get();
  }

  public Categoria actualizar(Long id, CategoriaSolicitud solicitud) {
    Categoria categoria = buscarPorId(id);
    String nombre = solicitud.nombre().trim();
    verificarNombreUnico(nombre, id);

    categoria.setNombre(nombre);
    categoria.setDescripcion(solicitud.descripcion());
    return categoriaRepository.save(categoria);
  }

  public void eliminar(Long id) {
    Categoria categoria = buscarPorId(id);
    categoriaRepository.delete(categoria);
  }

  private void verificarNombreUnico(String nombre, Long idActual) {
    Optional<Categoria> existente = categoriaRepository.findByNombreIgnoreCase(nombre);
    if (existente.isPresent() && (idActual == null || !existente.get().getId().equals(idActual))) {
      throw new ValidacionException("Ya existe una categoria con ese nombre");
    }
  }
}
