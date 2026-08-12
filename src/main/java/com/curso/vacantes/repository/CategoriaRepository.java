package com.curso.vacantes.repository;

import com.curso.vacantes.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio para el acceso a datos de categorías. */
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    boolean existsByNombreIgnoreCase(String nombre);
}
