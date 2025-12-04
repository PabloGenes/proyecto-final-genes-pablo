package com.techlab.productos;

import com.techlab.productos.dto.CategoriaSolicitud;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

  private final CategoriaService categoriaService;

  public CategoriaController(CategoriaService categoriaService) {
    this.categoriaService = categoriaService;
  }

  @PostMapping
  public Categoria crear(@Valid @RequestBody CategoriaSolicitud solicitud) {
    return categoriaService.crear(solicitud);
  }

  @GetMapping
  public List<Categoria> listar() {
    return categoriaService.listar();
  }

  @GetMapping("/{id}")
  public Categoria buscar(@PathVariable Long id) {
    return categoriaService.buscarPorId(id);
  }

  @PutMapping("/{id}")
  public Categoria actualizar(@PathVariable Long id, @Valid @RequestBody CategoriaSolicitud solicitud) {
    return categoriaService.actualizar(id, solicitud);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void eliminar(@PathVariable Long id) {
    categoriaService.eliminar(id);
  }
}
