package com.techlab.productos;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

  boolean existsByNombreIgnoreCase(String nombre);

  Optional<Categoria> findByNombreIgnoreCase(String nombre);
}
