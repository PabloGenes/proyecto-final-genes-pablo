package com.techlab.productos;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

  List<Producto> findByEliminadoFalse();

  List<Producto> findByNombreContainingIgnoreCaseAndEliminadoFalse(String nombre);

  List<Producto> findByCategoriaIdAndEliminadoFalse(Long categoriaId);

  List<Producto> findByCategoriaIdAndNombreContainingIgnoreCaseAndEliminadoFalse(Long categoriaId, String nombre);
}
