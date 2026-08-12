package com.curso.vacantes.repository;

import com.curso.vacantes.model.Vacante;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data genera la implementación CRUD y las consultas derivadas en tiempo de ejecución. */
public interface VacanteRepository extends JpaRepository<Vacante, Long> {

    List<Vacante> findByCategoriaId(Long categoriaId);

    List<Vacante> findByEmpresaContainingIgnoreCase(String empresa);

    boolean existsByCategoriaId(Long categoriaId);
}
